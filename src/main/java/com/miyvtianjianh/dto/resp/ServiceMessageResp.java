package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceMessageResp {
    private Long id;
    private Long userId;
    private String role;
    private String content;
    private Integer handled;
    private LocalDateTime createdTime;
}