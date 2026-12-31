package com.miyvtianjianh.task;

import com.miyvtianjianh.service.impl.CommentVectorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommentEmbeddingBackfillTask {

    private static final int BATCH_SIZE = 20;

    private final CommentVectorService commentVectorService;

    @Scheduled(fixedDelay = 30000, initialDelay = 45000)
    public void backfill() {
        try {
            long pending = commentVectorService.countPending();
            if (pending <= 0) return;
            int done = commentVectorService.indexPending(BATCH_SIZE);
            if (done > 0) {
                log.info("评论向量回填完成 {} 条，剩余 {} 条", done, pending - done);
            }
        } catch (Exception e) {
            log.error("评论向量回填任务异常", e);
        }
    }
}