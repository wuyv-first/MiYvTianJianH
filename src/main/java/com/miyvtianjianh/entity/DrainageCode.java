package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DrainageCode {
    private Long id;
    private String code;
    private String type;
    private Long userId;
    private Long sessionId;
    private Long productId;
    private LocalDateTime expireTime;
    private Integer maxUse;
    private Integer usedCount;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}