package com.miyvtianjianh.agent.node;

import com.miyvtianjianh.agent.MiyuGraphState;
import com.miyvtianjianh.entity.CommentVectorRow;
import com.miyvtianjianh.entity.Product;
import com.miyvtianjianh.entity.Shop;
import com.miyvtianjianh.mapper.ProductMapper;
import com.miyvtianjianh.mapper.ShopMapper;
import com.miyvtianjianh.service.impl.CommentVectorService;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CommentAnalysisNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "comment_agent";

    private static final String ANALYST_PROMPT = """
            你是甜品店的选购参谋。下面给出【商品信息】和【真实评论片段】。
            请依次完成三件事：
            1. 用一两句话概括评论区整体反馈：整体满意度、被提到最多的优点；
            2. 指出评论里提到的缺点或需要注意的地方，评论没提到就明确说「评论中未提及」；
            3. 结合用户的问题给出明确的选购建议：推荐还是不推荐、更适合什么样的人，
               如果用户在对比两款，就说明各自适合的场景。
            关于商品名称的硬性规则：
            - 提到任何商品时，必须逐字使用【商品信息】中列出的商品名，一个字都不能改；
            - 评论片段里的商品名是顾客的口语叫法，可能与正式商品名不同（例如把「拿铁」说成「奶茶」、
              把「冰沙」说成「沙冰」），这些口语叫法绝不能当作商品名使用；
            - 【商品信息】中没有出现的商品，一律不得提及。
            严禁编造评论或商品信息中不存在的商品名、口味、价格和数据。
            输出纯文本，不要使用 Markdown 标题，总长度不超过 220 字。
            """;

    private static final int MIN_MEANINGFUL_LENGTH = 6;

    private static final int MATCH_CANDIDATE_LIMIT = 30;

    private static final int HOT_DIGEST_LIMIT = 5;

    private final ProductMapper productMapper;
    private final ShopMapper shopMapper;
    private final ChatModel chatModel;
    private final CommentVectorService vectorService;

    @Value("${ai.comment.sample-size:30}")
    private int sampleSize;

    public CommentAnalysisNode(ProductMapper productMapper,
                               ShopMapper shopMapper,
                               ChatModel chatModel,
                               CommentVectorService vectorService) {
        this.productMapper = productMapper;
        this.shopMapper = shopMapper;
        this.chatModel = chatModel;
        this.vectorService = vectorService;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {
        Map<String, Object> update = new HashMap<>();
        try {
            update.put(MiyuGraphState.KEY_COMMENT_ANALYSIS, analyze(state.userInput()));
        } catch (Exception e) {
            log.warn("评论区分析失败，降级为普通对话", e);
            update.put(MiyuGraphState.KEY_COMMENT_ANALYSIS, "");
        }
        return CompletableFuture.completedFuture(update);
    }

    private String analyze(String userInput) {
        Shop shop = shopMapper.selectDefaultShop();
        if (shop == null) return "";

        List<Product> candidates = productMapper.listHot(shop.getId(), MATCH_CANDIDATE_LIMIT);
        if (candidates == null) candidates = List.of();

        List<Product> mentioned = pickMentioned(candidates, userInput);
        List<Product> focus = mentioned.isEmpty()
                ? candidates.stream().limit(HOT_DIGEST_LIMIT).toList()
                : mentioned;

        CommentDigest comment = buildCommentDigest(shop.getId(), mentioned, candidates, userInput);

        List<Product> digestProducts = new ArrayList<>(focus);
        Set<Long> digestIds = focus.stream().map(Product::getId).collect(Collectors.toSet());
        for (Product p : candidates) {
            if (comment.productIds().contains(p.getId()) && digestIds.add(p.getId())) {
                digestProducts.add(p);
            }
        }

        String productDigest = buildProductDigest(digestProducts);
        String commentDigest = comment.text();

        if (productDigest.isBlank() && commentDigest.isBlank()) {
            return "本店暂无已公开的评论数据，建议以到店实际体验为准。";
        }

        StringBuilder payload = new StringBuilder();
        payload.append("【用户的问题】\n").append(userInput == null ? "" : userInput.trim()).append('\n');
        if (!productDigest.isBlank()) {
            payload.append("\n【商品信息】\n").append(productDigest).append('\n');
        }
        payload.append("\n【真实评论片段】\n")
                .append(commentDigest.isBlank() ? "本店暂无已公开的有效评论。" : commentDigest);

        String summary = chatModel.chat(List.of(
                SystemMessage.from(ANALYST_PROMPT),
                UserMessage.from(payload.toString())
        )).aiMessage().text();

        return summary == null ? "" : summary.trim();
    }

    private List<Product> pickMentioned(List<Product> candidates, String userInput) {
        if (userInput == null || userInput.isBlank() || candidates.isEmpty()) return List.of();
        String input = userInput.replaceAll("\\s+", "");
        List<Product> hit = new ArrayList<>();
        for (Product p : candidates) {
            String name = p.getName();
            if (name == null || name.isBlank()) continue;
            if (input.contains(name.replaceAll("\\s+", ""))) {
                hit.add(p);
            }
        }
        return hit;
    }

    private String buildProductDigest(List<Product> products) {
        if (products == null || products.isEmpty()) return "";
        return products.stream()
                .map(p -> {
                    StringBuilder sb = new StringBuilder("· ").append(p.getName());
                    if (p.getPrice() != null) sb.append("（￥").append(p.getPrice()).append("）");
                    if (p.getScoreAvg() != null && p.getScoreAvg().signum() > 0) {
                        sb.append(" 评分").append(p.getScoreAvg());
                    }
                    String desc = p.getDescription();
                    if (desc != null && !desc.isBlank()) {
                        sb.append("\n  描述：").append(trim(desc, 80));
                    }
                    String healing = p.getHealingDesc();
                    if (healing != null && !healing.isBlank()) {
                        sb.append("\n  风味：").append(trim(healing, 60));
                    }
                    return sb.toString();
                })
                .collect(Collectors.joining("\n"));
    }

    private record CommentDigest(String text, Set<Long> productIds) {
    }

    private CommentDigest buildCommentDigest(Long shopId, List<Product> mentioned, List<Product> candidates, String userInput) {
        List<String> lines = new ArrayList<>();
        Map<Long, String> names = candidates.stream()
                .collect(Collectors.toMap(Product::getId, Product::getName, (a, b) -> a));

        List<CommentVectorRow> picked;
        if (mentioned.isEmpty()) {
            picked = vectorService.search(userInput, null, shopId, sampleSize);
        } else {
            picked = vectorService.searchMany(userInput,
                    mentioned.stream().map(Product::getId).toList(), shopId, sampleSize);
        }
        if (picked.isEmpty()) {
            picked = vectorService.search(userInput, null, shopId, sampleSize);
        }
        if (picked.isEmpty()) {
            return new CommentDigest("", Set.of());
        }

        Set<Long> seenIds = new HashSet<>();
        List<CommentVectorRow> filtered = picked.stream()
                .filter(c -> isMeaningful(c.getContent()))
                .filter(c -> c.getId() == null || seenIds.add(c.getId()))
                .collect(Collectors.toList());
        if (filtered.isEmpty()) return new CommentDigest("", Set.of());

        CommentVectorService.Sentiment sentiment = vectorService.detectSentiment(userInput);
        if (sentiment != CommentVectorService.Sentiment.ALL) {
            lines.add("（用户关注方向：" + sentimentLabel(sentiment) + "）");
        }
        Set<Long> productIds = new HashSet<>();
        for (CommentVectorRow c : filtered) {
            if (c.getProductId() != null) productIds.add(c.getProductId());
            lines.add("★" + c.getStar() + " " + names.getOrDefault(c.getProductId(), "该商品")
                    + "：" + trim(c.getContent(), 60));
        }
        return new CommentDigest(String.join("\n", lines), productIds);
    }

    private static String sentimentLabel(CommentVectorService.Sentiment sentiment) {
        return switch (sentiment) {
            case POSITIVE -> "好评、优点";
            case NEGATIVE -> "差评、问题与踩雷点";
            case NEUTRAL -> "中性评价、平平无奇之处";
            default -> "整体反馈";
        };
    }

    private static boolean isMeaningful(String content) {
        if (content == null) return false;
        String flat = content.trim();
        if (flat.length() < MIN_MEANINGFUL_LENGTH) return false;
        long chinese = flat.codePoints().filter(cp -> cp >= 0x4E00 && cp <= 0x9FFF).count();
        return chinese >= 3;
    }

    private static String trim(String text, int max) {
        if (text == null) return "";
        String flat = text.replaceAll("\\s+", " ");
        return flat.length() <= max ? flat : flat.substring(0, max) + "…";
    }
}