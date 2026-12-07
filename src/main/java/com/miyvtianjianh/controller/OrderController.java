package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.CreateOrderReq;
import com.miyvtianjianh.dto.req.PayOrderReq;
import com.miyvtianjianh.dto.req.QueryOrderPageReq;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;
import com.miyvtianjianh.dto.resp.PayOrderResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderDetailResp> create(@Valid @RequestBody CreateOrderReq req) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.create(userId, req));
    }

    @GetMapping
    public ApiResponse<PageResult<OrderListItemResp>> list(QueryOrderPageReq req) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.listPage(userId, req));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderDetailResp> detail(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.getDetail(userId, orderId));
    }

    @PostMapping("/pay")
    public ApiResponse<PayOrderResp> pay(@Valid @RequestBody PayOrderReq req) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.pay(userId, req));
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<OrderDetailResp> cancel(@PathVariable Long orderId,
                                               @RequestParam(required = false) String reason) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.cancel(userId, orderId, reason));
    }

    @PostMapping("/{orderId}/confirm")
    public ApiResponse<OrderDetailResp> confirm(@PathVariable Long orderId) {
        Long userId = UserContext.getUserId();
        return ApiResponse.ok(orderService.confirm(userId, orderId));
    }
}