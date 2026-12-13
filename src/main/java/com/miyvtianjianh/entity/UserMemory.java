package com.miyvtianjianh.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserMemory {
    private Long id;
    private Long userId;
    private String memoryKey;
    private String memoryValue;
    private String memoryType;
    private BigDecimal confidence;
    private Long sourceSessionId;
    private Integer hitCount;
    private LocalDateTime lastHitTime;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}