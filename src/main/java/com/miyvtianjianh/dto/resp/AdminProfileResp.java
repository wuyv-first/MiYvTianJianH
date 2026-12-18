package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminProfileResp {

    private Long userId;
    private Long shopId;
    private String username;
    private String realName;
    private String role;
    private Integer status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdTime;
}