package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatSessionResp {
    private Long id;
    private String title;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer messageCount;
}