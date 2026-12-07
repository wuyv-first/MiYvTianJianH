package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatSendReq {

    private Long sessionId;

    @NotBlank
    @Size(max = 1000)
    private String content;

    private String emotionTag;

    private String source;
}