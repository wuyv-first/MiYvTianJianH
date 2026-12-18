package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class TokenResp {
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
    private String tokenType = "Bearer";
    private String adminAccessToken;
    private Long adminUserId;
    private Long adminShopId;
    private String adminUsername;
    private String adminRealName;
    private String adminRole;
}