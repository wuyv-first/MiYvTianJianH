package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ApplyRefundReq {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotNull(message = "退款类型不能为空")
    private String refundType;

    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额必须大于0")
    private BigDecimal refundAmount;

    private String reason;

    private String description;

    private List<String> images;

    private List<RefundItemReq> items;

    @Data
    public static class RefundItemReq {
        @NotNull(message = "订单明细ID不能为空")
        private Long orderItemId;
        private Integer quantity;
    }
}