package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponResp {
    private Long id;
    private String name;
    private BigDecimal thresholdAmount;
    private BigDecimal reduceAmount;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
}