package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundItem {
    private Long id;
    private Long refundId;
    private Long orderId;
    private Long orderItemId;
    private Integer quantity;
    private BigDecimal amount;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}