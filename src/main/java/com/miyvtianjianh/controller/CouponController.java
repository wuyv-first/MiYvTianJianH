package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.resp.CouponResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping
    public ApiResponse<List<CouponResp>> listAvailable() {
        return ApiResponse.ok(couponService.listAvailable());
    }

    @PostMapping("/{id}/claim")
    public ApiResponse<Void> claim(@PathVariable Long id) {
        couponService.claim(UserContext.getUserId(), id);
        return ApiResponse.ok();
    }

    @GetMapping("/mine")
    public ApiResponse<List<CouponResp>> mine() {
        return ApiResponse.ok(couponService.listMine(UserContext.getUserId()));
    }

    @GetMapping("/expired")
    public ApiResponse<List<CouponResp>> expired() {
        return ApiResponse.ok(couponService.listExpired(UserContext.getUserId()));
    }
}