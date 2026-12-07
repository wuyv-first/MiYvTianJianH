package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ServiceMessageSendReq {

    @NotBlank
    @Size(max = 500)
    private String content;

    private Long userId;
}