package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MerchantUser {
    private Long id;
    private Long shopId;
    private String username;
    private String passwordHash;
    private String realName;
    private String role;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}