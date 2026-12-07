package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.LoginReq;
import com.miyvtianjianh.dto.req.RefreshTokenReq;
import com.miyvtianjianh.dto.req.SendSmsReq;
import com.miyvtianjianh.dto.resp.TokenResp;

public interface AuthService {

    void sendSms(SendSmsReq req);

    TokenResp login(LoginReq req);

    TokenResp refresh(RefreshTokenReq req);

    void logout(Long userId, String terminal);
}