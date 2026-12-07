package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class TokenResp {
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private String tokenType = "Bearer";
}