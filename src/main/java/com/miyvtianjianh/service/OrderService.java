package com.miyvtianjianh.service;

import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.CreateOrderReq;
import com.miyvtianjianh.dto.req.PayOrderReq;
import com.miyvtianjianh.dto.req.QueryOrderPageReq;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;
import com.miyvtianjianh.dto.resp.PayOrderResp;

public interface OrderService {

    OrderDetailResp create(Long userId, CreateOrderReq req);

    OrderDetailResp getDetail(Long userId, Long orderId);

    PageResult<OrderListItemResp> listPage(Long userId, QueryOrderPageReq req);

    PayOrderResp pay(Long userId, PayOrderReq req);

    OrderDetailResp cancel(Long userId, Long orderId, String reason);

    OrderDetailResp confirm(Long userId, Long orderId);

    int autoConfirmTimeoutOrders();

    int closeExpiredOrders();

    void handlePaymentSuccess(String payNo, String channelTradeNo, String callbackBody);
}