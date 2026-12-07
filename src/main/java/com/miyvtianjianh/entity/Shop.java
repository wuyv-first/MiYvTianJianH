package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Shop {
    private Long id;
    private String name;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String businessHours;
    private Integer status;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}