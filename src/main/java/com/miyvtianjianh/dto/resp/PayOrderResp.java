package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayOrderResp {

    private Long orderId;
    private String orderNo;
    private BigDecimal payAmount;
    private String channel;
    private String payStatus;
    private String payUrl;
    private String payQrCode;
}