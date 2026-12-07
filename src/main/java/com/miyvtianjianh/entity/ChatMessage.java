package com.miyvtianjianh.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessage {
    private Long id;
    private Long sessionId;
    private Long userId;
    private Integer seq;
    private String role;
    private byte[] contentCipher;
    private String emotionTag;
    private Integer tokenCount;
    private Integer hasRecommend;
    private Integer finishState;
    private Integer safetyFlag;
    private LocalDateTime createdTime;
}