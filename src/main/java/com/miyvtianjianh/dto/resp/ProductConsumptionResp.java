package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductConsumptionResp {

    private Long productId;

    private String productName;

    private String productImage;

    private long totalQuantity;

    private BigDecimal totalAmount;
}