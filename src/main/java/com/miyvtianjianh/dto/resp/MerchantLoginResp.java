package com.miyvtianjianh.dto.resp;

import lombok.Data;

@Data
public class MerchantLoginResp {

    private Long userId;
    private Long shopId;
    private String username;
    private String realName;
    private String role;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}