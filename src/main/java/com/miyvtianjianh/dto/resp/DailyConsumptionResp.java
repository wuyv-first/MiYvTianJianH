package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DailyConsumptionResp {

    private String date;

    private BigDecimal totalAmount;

    private long totalQuantity;

    private List<DailyItem> items;

    @Data
    public static class DailyItem {
        private Long productId;
        private String productName;
        private String productImage;
        private long quantity;
        private BigDecimal amount;
    }
}