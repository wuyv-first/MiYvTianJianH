package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Refund {
    private Long id;
    private String refundNo;
    private String dedupeKey;
    private Long orderId;
    private String orderNo;
    private Long paymentId;
    private Long userId;
    private Long shopId;
    private BigDecimal refundAmount;
    private String refundType;
    private String reason;
    private String status;
    private Long auditUserId;
    private LocalDateTime auditTime;
    private String rejectReason;
    private String channelRefundNo;
    private LocalDateTime successTime;
    private Integer version;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String orderStatus;
}