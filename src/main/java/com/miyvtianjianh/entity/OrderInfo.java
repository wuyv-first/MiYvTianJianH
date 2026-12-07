package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderInfo {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long shopId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private Long userCouponId;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;
    private Integer deliveryType;
    private Long addressId;
    private String receiverName;
    private byte[] receiverPhoneCipher;
    private String receiverPhoneMask;
    private String receiverAddress;
    private String appointmentTime;
    private String remark;
    private String idempotentToken;
    private String status;
    private LocalDateTime expireTime;
    private LocalDateTime payTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private Integer stockReleased;
    private BigDecimal refundedAmount;
    private BigDecimal refundingAmount;
    private Integer soldCounted;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}