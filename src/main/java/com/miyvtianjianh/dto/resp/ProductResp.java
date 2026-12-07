package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductResp {
    private Long id;
    private Long categoryId;
    private String name;
    private String image;
    private String description;
    private String healingDesc;
    private BigDecimal price;
    private Integer stock;
    private Integer soldCount;
    private BigDecimal scoreAvg;
    private List<String> emotionTags;
    private Integer status;
}