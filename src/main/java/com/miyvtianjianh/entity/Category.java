package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Category {
    private Long id;
    private Long shopId;
    private String name;
    private Integer sortNo;
    private Integer status;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}