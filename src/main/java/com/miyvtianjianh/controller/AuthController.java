package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.LoginReq;
import com.miyvtianjianh.dto.req.RefreshTokenReq;
import com.miyvtianjianh.dto.req.SendSmsReq;
import com.miyvtianjianh.dto.resp.TokenResp;
import com.miyvtianjianh.security.TerminalType;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sms-code")
    public ApiResponse<Void> sendSms(@Valid @RequestBody SendSmsReq req) {
        authService.sendSms(req);
        return ApiResponse.ok();
    }

    @PostMapping("/login")
    public ApiResponse<TokenResp> login(@Valid @RequestBody LoginReq req) {
        return ApiResponse.ok(authService.login(req));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResp> refresh(@Valid @RequestBody RefreshTokenReq req) {
        return ApiResponse.ok(authService.refresh(req));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout(UserContext.getUserId(),
                UserContext.getTerminal() == null ? null : UserContext.getTerminal().name());
        return ApiResponse.ok();
    }
}