package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdminStatsResp {

    private List<DayPoint> daily;

    private List<RankItem> productRank;

    private BigDecimal totalRevenue;

    private Long totalOrderCount;

    private BigDecimal avgOrderAmount;

    @Data
    public static class DayPoint {
        private String date;
        private Long orderCount;
        private BigDecimal revenue;
    }

    @Data
    public static class RankItem {
        private String name;
        private Long quantity;
        private BigDecimal amount;
    }
}