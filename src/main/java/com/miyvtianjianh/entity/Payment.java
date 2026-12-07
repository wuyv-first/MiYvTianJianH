package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Payment {
    private Long id;
    private String payNo;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private String channel;
    private BigDecimal amount;
    private String status;
    private String tradeNo;
    private String callbackRaw;
    private LocalDateTime payTime;
    private LocalDateTime expireTime;
    private Integer version;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}