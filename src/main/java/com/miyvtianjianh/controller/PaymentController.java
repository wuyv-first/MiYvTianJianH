package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final OrderService orderService;

    @PostMapping("/callback/{channel}")
    public ApiResponse<Map<String, String>> callback(@PathVariable String channel,
                                                     @RequestBody String body) {
        log.info("Payment callback channel={}, body={}", channel, body);
        Map<String, String> params = parseCallback(body);
        String payNo = params.get("pay_no");
        String channelTradeNo = params.get("channel_trade_no");
        if ("SUCCESS".equals(params.get("result")) && payNo != null) {
            orderService.handlePaymentSuccess(payNo, channelTradeNo, body);
        }
        return ApiResponse.ok(Map.of("code", "SUCCESS", "message", "OK"));
    }

    private Map<String, String> parseCallback(String body) {
        Map<String, String> result = new java.util.HashMap<>();
        try {
            com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<?, ?> map = om.readValue(body, Map.class);
            map.forEach((k, v) -> result.put(String.valueOf(k), v == null ? null : String.valueOf(v)));
        } catch (Exception e) {
            log.warn("Parse callback body failed: {}", e.getMessage());
        }
        return result;
    }
}