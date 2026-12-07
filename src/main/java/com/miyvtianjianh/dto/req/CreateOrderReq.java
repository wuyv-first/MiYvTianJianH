package com.miyvtianjianh.dto.req;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderReq {

    @NotNull(message = "配送类型不能为空")
    private Integer deliveryType;

    private Long addressId;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String appointmentTime;

    private Long couponId;

    private String remark;

    @NotNull(message = "商品列表不能为空")
    private List<OrderItemReq> items;

    @Data
    public static class OrderItemReq {
        @NotNull(message = "商品ID不能为空")
        private Long productId;
        private String productSpec;
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}