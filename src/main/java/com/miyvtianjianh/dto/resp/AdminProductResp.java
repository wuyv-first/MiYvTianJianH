package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminProductResp {

    private Long id;

    private String name;

    private String image;

    private BigDecimal price;

    private Integer stock;

    private Integer soldCount;

    private BigDecimal scoreAvg;

    private Integer status;

    private Long categoryId;

    private String description;

    private String healingDesc;

    private String emotionTags;

    private Boolean lowStock;

    private LocalDateTime updatedTime;
}