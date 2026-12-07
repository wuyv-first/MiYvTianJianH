package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.ApplyRefundReq;
import com.miyvtianjianh.dto.resp.RefundResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.RefundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService refundService;

    @PostMapping
    public ApiResponse<RefundResp> apply(@Valid @RequestBody ApplyRefundReq req) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(refundService.apply(userId, req));
    }

    @GetMapping("/{refundId}")
    public ApiResponse<RefundResp> detail(@PathVariable Long refundId) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(refundService.getDetail(userId, refundId));
    }
}