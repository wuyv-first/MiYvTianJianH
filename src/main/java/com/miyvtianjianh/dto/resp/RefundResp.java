package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundResp {

    private Long id;
    private String refundNo;
    private Long orderId;
    private String orderNo;
    private BigDecimal refundAmount;
    private String refundType;
    private String reason;
    private String status;
    private String orderStatus;
    private String rejectReason;
    private LocalDateTime createdTime;
    private LocalDateTime auditTime;
    private LocalDateTime successTime;
}