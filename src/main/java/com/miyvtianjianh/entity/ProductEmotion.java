package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProductEmotion {
    private Long id;
    private Long productId;
    private Long shopId;
    private String emotionTag;
    private Integer weight;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}