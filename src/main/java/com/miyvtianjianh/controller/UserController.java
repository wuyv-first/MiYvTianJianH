package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.UpdateUserReq;
import com.miyvtianjianh.dto.resp.UserResp;
import com.miyvtianjianh.dto.resp.UserStatsResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserResp> me() {
        return ApiResponse.ok(userService.getCurrent(UserContext.getUserId()));
    }

    @PatchMapping("/me")
    public ApiResponse<UserResp> updateMe(@RequestBody UpdateUserReq req) {
        return ApiResponse.ok(userService.updateCurrent(UserContext.getUserId(), req));
    }

    @GetMapping("/me/stats")
    public ApiResponse<UserStatsResp> stats() {
        return ApiResponse.ok(userService.getStats(UserContext.getUserId()));
    }
}