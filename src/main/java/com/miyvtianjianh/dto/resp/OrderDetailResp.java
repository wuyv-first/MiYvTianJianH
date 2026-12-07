package com.miyvtianjianh.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDetailResp {

    private Long id;
    private String orderNo;
    private Long shopId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    private BigDecimal payAmount;
    private Integer deliveryType;
    private String status;
    private String receiverName;
    private String receiverPhoneMask;
    private String receiverAddress;
    private String appointmentTime;
    private String remark;
    private LocalDateTime expireTime;
    private LocalDateTime payTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private String refundStatus;
    private BigDecimal refundAmount;
    private List<OrderItemResp> items;

    @Data
    public static class OrderItemResp {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private String specSnapshot;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
        private Integer refundStatus;
        private Integer commented;
    }
}