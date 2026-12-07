package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAddress {
    private Long id;
    private Long userId;
    private String receiverName;
    private byte[] phoneCipher;
    private String phoneMask;
    private String region;
    private String detail;
    private Integer isDefault;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}