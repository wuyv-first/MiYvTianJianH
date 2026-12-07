package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DrainageCodeReq {

    private Long sessionId;

    private Long productId;
}