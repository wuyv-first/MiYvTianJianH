package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayOrderReq {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "支付渠道不能为空")
    private String channel;
}