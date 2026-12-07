package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceMessage {
    private Long id;
    private Long userId;
    private Long shopId;
    private String role;
    private String content;
    private Integer handled;
    private LocalDateTime createdTime;
}