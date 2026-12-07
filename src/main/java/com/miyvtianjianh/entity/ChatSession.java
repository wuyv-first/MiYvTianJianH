package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatSession {
    private Long id;
    private Long userId;
    private String source;
    private String title;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer messageCount;
    private Integer lastSeq;
    private String modelVersion;
    private String promptVersion;
    private Integer status;
    private Integer version;
    private Long deleted;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
}