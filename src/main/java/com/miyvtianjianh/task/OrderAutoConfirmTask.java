package com.miyvtianjianh.task;

import com.miyvtianjianh.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderAutoConfirmTask {

    private final OrderService orderService;

    @Scheduled(fixedDelay = 60000, initialDelay = 60000)
    public void autoConfirm() {
        try {
            int count = orderService.autoConfirmTimeoutOrders();
            if (count > 0) {
                log.info("自动确认收货完成，共处理 {} 笔订单", count);
            }
        } catch (Exception e) {
            log.error("自动确认收货任务异常", e);
        }
    }

    @Scheduled(fixedDelay = 60000, initialDelay = 30000)
    public void closeExpired() {
        try {
            int count = orderService.closeExpiredOrders();
            if (count > 0) {
                log.info("超时未支付订单自动取消完成，共处理 {} 笔订单", count);
            }
        } catch (Exception e) {
            log.error("超时关单任务异常", e);
        }
    }
}