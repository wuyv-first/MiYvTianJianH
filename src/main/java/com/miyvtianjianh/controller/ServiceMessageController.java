package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.dto.req.ServiceMessageSendReq;
import com.miyvtianjianh.dto.resp.ServiceMessageResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.ServiceMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/service-messages")
@RequiredArgsConstructor
public class ServiceMessageController {

    private final ServiceMessageService serviceMessageService;

    @GetMapping
    public ApiResponse<List<ServiceMessageResp>> list() {
        return ApiResponse.ok(serviceMessageService.listForUser(UserContext.getUserId()));
    }

    @PostMapping
    public ApiResponse<ServiceMessageResp> send(@Valid @RequestBody ServiceMessageSendReq req) {
        return ApiResponse.ok(serviceMessageService.sendByUser(UserContext.getUserId(), req.getContent()));
    }

    @PostMapping("/read")
    public ApiResponse<Void> markRead() {
        serviceMessageService.markHandledByUser(UserContext.getUserId());
        return ApiResponse.ok();
    }
}