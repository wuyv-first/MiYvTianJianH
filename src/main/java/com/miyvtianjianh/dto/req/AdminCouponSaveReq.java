package com.miyvtianjianh.dto.req;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminCouponSaveReq {

    private String name;

    private BigDecimal thresholdAmount;

    private BigDecimal reduceAmount;

    private Integer totalStock;

    private Integer perUserLimit;

    private LocalDateTime validFrom;

    private LocalDateTime validTo;

    private Integer status;
}
