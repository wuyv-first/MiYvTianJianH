package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderItem {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long shopId;
    private Long productId;
    private String productName;
    private String productImage;
    private String specSnapshot;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private Integer commented;
    private Integer refundStatus;
    private Integer refundedQuantity;
    private Integer refundingQuantity;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}