package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserCoupon {
    private Long id;
    private Long couponId;
    private Long userId;
    private Integer status;
    private Long orderId;
    private LocalDateTime receivedTime;
    private LocalDateTime usedTime;
    private LocalDateTime expireTime;
    private Integer version;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}