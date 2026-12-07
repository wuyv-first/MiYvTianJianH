package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Coupon {
    private Long id;
    private String name;
    private BigDecimal thresholdAmount;
    private BigDecimal reduceAmount;
    private Integer totalStock;
    private Integer issuedCount;
    private Integer perUserLimit;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}