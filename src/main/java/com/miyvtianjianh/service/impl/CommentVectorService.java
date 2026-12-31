package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.entity.CommentVectorRow;
import com.miyvtianjianh.mapper.CommentMapper;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Service
public class CommentVectorService {

    public enum Sentiment {
        POSITIVE, NEGATIVE, NEUTRAL, ALL
    }

    private static final Set<String> POSITIVE_WORDS = Set.of(
            "好评", "推荐", "值得", "满意", "喜欢", "惊艳", "好吃", "好喝", "不错", "棒", "赞",
            "优点", "亮点", "夸", "回购", "必点", "顺滑", "清爽", "划算", "值这个价", "好吃好喝"
    );

    private static final Set<String> NEGATIVE_WORDS = Set.of(
            "差评", "不好", "难喝", "难吃", "踩雷", "避雷", "缺点", "问题", "失望", "翻车",
            "太甜", "太腻", "太苦", "太酸", "贵", "不值", "拉肚子", "异物", "变质", "投诉",
            "退钱", "退款", "别买", "不推荐", "恶心", "齁"
    );

    private static final Set<String> NEUTRAL_WORDS = Set.of(
            "一般", "普通", "还行", "凑合", "中规中矩", "没什么特别", "没有特别", "平淡", "无感"
    );

    private static final String EMBEDDING_MODEL_TAG = "qwen3-embedding:0.6b";

    private static final int MIN_INDEXABLE_LENGTH = 6;

    private final CommentMapper commentMapper;
    private final EmbeddingModel embeddingModel;
    private final ExecutorService indexExecutor;
    private final ExecutorService queryExecutor;

    @Value("${ai.comment.vector-enabled:true}")
    private boolean vectorEnabled;

    @Value("${ai.comment.vector-prefilter-limit:600}")
    private int prefilterLimit;

    @Value("${ai.comment.query-timeout-ms:5000}")
    private long queryTimeoutMs;

    @Value("${ai.embedding.dimension:1024}")
    private int expectedDimension;

    public CommentVectorService(CommentMapper commentMapper, EmbeddingModel embeddingModel) {
        this.commentMapper = commentMapper;
        this.embeddingModel = embeddingModel;
        this.indexExecutor = buildIndexExecutor();
        this.queryExecutor = buildQueryExecutor();
    }

    public Sentiment detectSentiment(String userInput) {
        if (userInput == null || userInput.isBlank()) return Sentiment.ALL;
        String input = userInput.toLowerCase();
        boolean negative = containsAny(input, NEGATIVE_WORDS);
        boolean positive = containsAny(input, POSITIVE_WORDS);
        boolean neutral = containsAny(input, NEUTRAL_WORDS);
        if (negative) return Sentiment.NEGATIVE;
        if (positive) return Sentiment.POSITIVE;
        if (neutral) return Sentiment.NEUTRAL;
        return Sentiment.ALL;
    }

    private static boolean containsAny(String input, Set<String> words) {
        for (String w : words) {
            if (input.contains(w)) return true;
        }
        return false;
    }

    public List<CommentVectorRow> search(String userInput, Long productId, Long shopId, int topK) {
        if (topK <= 0) return List.of();
        return searchWithVector(userInput, productId, shopId, topK, null);
    }

    public List<CommentVectorRow> searchMany(String userInput, List<Long> productIds, Long shopId, int topK) {
        if (topK <= 0 || productIds == null || productIds.isEmpty()) return List.of();
        float[] queryVector = vectorEnabled ? embedQuery(userInput) : null;
        List<List<CommentVectorRow>> perProduct = new ArrayList<>(productIds.size());
        for (Long pid : productIds) {
            perProduct.add(searchWithVector(userInput, pid, shopId, topK, queryVector));
        }
        List<CommentVectorRow> merged = new ArrayList<>(topK);
        Set<Long> seen = new HashSet<>();
        int round = 0;
        boolean advanced = true;
        while (merged.size() < topK && advanced) {
            advanced = false;
            for (List<CommentVectorRow> list : perProduct) {
                if (round >= list.size()) continue;
                advanced = true;
                CommentVectorRow row = list.get(round);
                if (row.getId() == null || seen.add(row.getId())) {
                    merged.add(row);
                    if (merged.size() >= topK) break;
                }
            }
            round++;
        }
        return merged;
    }

    private List<CommentVectorRow> searchWithVector(String userInput, Long productId, Long shopId,
                                                    int topK, float[] queryVector) {
        Sentiment sentiment = detectSentiment(userInput);

        List<CommentVectorRow> candidates = loadCandidates(productId, shopId, sentiment);
        if (candidates.isEmpty() && sentiment != Sentiment.ALL) {
            log.debug("情感桶 {} 无候选，回退全量检索", sentiment);
            sentiment = Sentiment.ALL;
            candidates = loadCandidates(productId, shopId, Sentiment.ALL);
        }
        if (candidates.isEmpty()) return List.of();

        if (!vectorEnabled || userInput == null || userInput.isBlank()) {
            return rankByHeuristic(candidates, sentiment, topK);
        }

        if (queryVector == null) {
            queryVector = embedQuery(userInput);
        }
        if (queryVector == null) {
            return rankByHeuristic(candidates, sentiment, topK);
        }

        List<Scored> scored = new ArrayList<>(candidates.size());
        int missing = 0;
        for (CommentVectorRow row : candidates) {
            float[] vector = VectorCodec.toVector(row.getEmbedding());
            if (vector == null || vector.length != queryVector.length) {
                missing++;
                continue;
            }
            scored.add(new Scored(row, VectorCodec.cosine(queryVector, vector)));
        }
        if (scored.isEmpty()) {
            log.debug("候选集无可用向量（缺 {} 条），降级为启发式排序", missing);
            return rankByHeuristic(candidates, sentiment, topK);
        }
        if (missing > 0) {
            log.debug("语义检索：{} 条候选缺向量已跳过，参与打分 {} 条", missing, scored.size());
        }
        scored.sort(Comparator.comparingDouble(Scored::score).reversed());
        List<CommentVectorRow> result = new ArrayList<>(Math.min(topK, scored.size()));
        for (int i = 0; i < scored.size() && result.size() < topK; i++) {
            result.add(scored.get(i).row());
        }
        return result;
    }

    private List<CommentVectorRow> loadCandidates(Long productId, Long shopId, Sentiment sentiment) {
        Integer minStar = null;
        Integer maxStar = null;
        switch (sentiment) {
            case POSITIVE -> minStar = 4;
            case NEGATIVE -> maxStar = 2;
            case NEUTRAL -> {
                minStar = 3;
                maxStar = 3;
            }
            default -> {
            }
        }
        List<CommentVectorRow> rows = commentMapper.listVectorCandidates(
                productId, shopId, minStar, maxStar, prefilterLimit);
        return rows == null ? List.of() : rows;
    }

    private float[] embedQuery(String text) {
        Future<float[]> future = null;
        try {
            future = queryExecutor.submit(() -> doEmbed(text));
            return future.get(queryTimeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            log.warn("查询向量计算超时（>{}ms），本次降级为启发式排序", queryTimeoutMs);
            return null;
        } catch (Exception e) {
            log.warn("本地 embedding 调用失败，评论检索降级为启发式排序: {}", e.getMessage());
            return null;
        }
    }

    private float[] doEmbed(String text) {
        Embedding embedding = embeddingModel.embed(text).content();
        float[] vector = embedding.vector();
        if (vector == null || vector.length == 0) return null;
        if (expectedDimension > 0 && vector.length != expectedDimension) {
            log.warn("查询向量维度 {} 与预期 {} 不一致，放弃语义排序", vector.length, expectedDimension);
            return null;
        }
        return vector;
    }

    private List<CommentVectorRow> rankByHeuristic(List<CommentVectorRow> candidates,
                                                   Sentiment sentiment,
                                                   int topK) {
        boolean preferLowStar = sentiment == Sentiment.NEGATIVE;
        Comparator<CommentVectorRow> byQuality = preferLowStar
                ? Comparator.comparingInt((CommentVectorRow r) -> r.getStar() == null ? 3 : r.getStar())
                        .thenComparing(r -> r.getLikeCount() == null ? 0 : r.getLikeCount(), Comparator.reverseOrder())
                        .thenComparing(r -> r.getId() == null ? 0L : r.getId(), Comparator.reverseOrder())
                : Comparator.comparingInt((CommentVectorRow r) -> r.getStar() == null ? 3 : r.getStar())
                        .reversed()
                        .thenComparing(r -> r.getLikeCount() == null ? 0 : r.getLikeCount(), Comparator.reverseOrder())
                        .thenComparing(r -> r.getId() == null ? 0L : r.getId(), Comparator.reverseOrder());
        List<CommentVectorRow> pool = new ArrayList<>(candidates);
        pool.sort(byQuality);
        return pool.size() <= topK ? pool : new ArrayList<>(pool.subList(0, topK));
    }

    public boolean indexComment(Long commentId, String content) {
        if (commentId == null) return false;
        if (content == null || content.isBlank() || content.trim().length() < MIN_INDEXABLE_LENGTH) {
            return false;
        }
        try {
            Embedding embedding = embeddingModel.embed(TextSegment.from(content)).content();
            byte[] bytes = VectorCodec.toBytes(embedding.vector());
            if (bytes == null) return false;
            commentMapper.updateEmbedding(commentId, bytes, EMBEDDING_MODEL_TAG);
            return true;
        } catch (Exception e) {
            log.warn("评论 {} 向量生成失败，稍后由回填任务补偿: {}", commentId, e.getMessage());
            return false;
        }
    }

    public void indexAfterCommit(Long commentId, String content) {
        if (commentId == null || content == null || content.trim().length() < MIN_INDEXABLE_LENGTH) return;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    indexAsync(commentId, content);
                }
            });
        } else {
            indexAsync(commentId, content);
        }
    }

    private void indexAsync(Long commentId, String content) {
        try {
            indexExecutor.execute(() -> indexComment(commentId, content));
        } catch (Exception e) {
            log.debug("向量索引任务入队失败，交由回填任务补偿: {}", e.getMessage());
        }
    }

    private ExecutorService buildIndexExecutor() {
        AtomicInteger counter = new AtomicInteger(1);
        return new ThreadPoolExecutor(
                1, 1, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(500),
                runnable -> {
                    Thread t = new Thread(runnable, "miyu-embedding-" + counter.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.DiscardPolicy());
    }

    private ExecutorService buildQueryExecutor() {
        AtomicInteger counter = new AtomicInteger(1);
        return new ThreadPoolExecutor(
                2, 2, 60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(64),
                runnable -> {
                    Thread t = new Thread(runnable, "miyu-embed-query-" + counter.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    public int indexPending(int batchSize) {
        if (batchSize <= 0) return 0;
        List<CommentVectorRow> pending = commentMapper.listPendingEmbedding(batchSize);
        if (pending == null || pending.isEmpty()) return 0;
        int ok = 0;
        for (CommentVectorRow row : pending) {
            if (indexComment(row.getId(), row.getContent())) ok++;
        }
        return ok;
    }

    public long countPending() {
        return commentMapper.countPendingEmbedding();
    }

    private record Scored(CommentVectorRow row, float score) {
    }
}