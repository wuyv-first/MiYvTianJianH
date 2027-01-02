package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DailyItemRow {

    private String date;

    private Long productId;

    private String productName;

    private String productImage;

    private long quantity;

    private BigDecimal amount;
}