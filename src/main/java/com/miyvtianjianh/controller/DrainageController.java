package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.DrainageCodeReq;
import com.miyvtianjianh.dto.resp.DrainageCodeResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.DrainageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/drainage")
@RequiredArgsConstructor
public class DrainageController {

    private final DrainageService drainageService;

    @PostMapping("/codes")
    public ApiResponse<DrainageCodeResp> generate(@RequestBody DrainageCodeReq req) {
        return ApiResponse.ok(drainageService.generate(UserContext.getUserId(), req));
    }
}