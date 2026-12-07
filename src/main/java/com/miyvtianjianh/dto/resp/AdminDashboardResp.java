package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AdminDashboardResp {

    private Long todayOrderCount;
    private BigDecimal todaySalesAmount;
    private Long monthOrderCount;
    private BigDecimal monthSalesAmount;
    private Long pendingRefundCount;
    private Long lowStockProductCount;
}