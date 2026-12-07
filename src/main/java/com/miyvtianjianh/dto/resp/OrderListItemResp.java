package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderListItemResp {

    private Long id;
    private String orderNo;
    private BigDecimal payAmount;
    private String status;
    private String refundStatus;
    private LocalDateTime createdTime;
    private List<OrderDetailResp.OrderItemResp> items;
}