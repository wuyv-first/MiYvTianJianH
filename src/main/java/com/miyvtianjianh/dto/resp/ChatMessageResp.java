package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ChatMessageResp {
    private Long id;
    private Integer seq;
    private String role;
    private String content;
    private String emotionTag;
    private LocalDateTime createdTime;
}