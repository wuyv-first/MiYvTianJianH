package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private Long id;
    private Long shopId;
    private Long categoryId;
    private String name;
    private String image;
    private String description;
    private String healingDesc;
    private BigDecimal price;
    private Integer stock;
    private Integer soldCount;
    private BigDecimal scoreAvg;
    private String specOptions;
    private String emotionTags;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}