package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminCouponResp {

    private Long id;

    private String name;

    private BigDecimal thresholdAmount;

    private BigDecimal reduceAmount;

    private Integer totalStock;

    private Integer issuedCount;

    private Integer perUserLimit;

    private Integer remainStock;

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    private Integer status;
}