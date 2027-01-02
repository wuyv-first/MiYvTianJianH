package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ConsumptionSummaryResp {

    private BigDecimal totalSpend;

    private long totalOrders;

    private long totalCups;

    private long totalProducts;
}