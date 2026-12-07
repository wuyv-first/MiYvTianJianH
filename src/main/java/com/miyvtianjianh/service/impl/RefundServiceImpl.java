package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.common.OrderConstants;
import com.miyvtianjianh.dto.req.ApplyRefundReq;
import com.miyvtianjianh.dto.resp.RefundResp;
import com.miyvtianjianh.entity.OrderInfo;
import com.miyvtianjianh.entity.OrderItem;
import com.miyvtianjianh.entity.Payment;
import com.miyvtianjianh.entity.Refund;
import com.miyvtianjianh.entity.RefundItem;
import com.miyvtianjianh.mapper.OrderItemMapper;
import com.miyvtianjianh.mapper.OrderMapper;
import com.miyvtianjianh.mapper.PaymentMapper;
import com.miyvtianjianh.mapper.RefundItemMapper;
import com.miyvtianjianh.mapper.RefundMapper;
import com.miyvtianjianh.service.RefundService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundMapper refundMapper;
    private final RefundItemMapper refundItemMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    private final IdGenerator idGenerator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundResp apply(Long userId, ApplyRefundReq req) {
        OrderInfo order = orderMapper.selectById(req.getOrderId());
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        if (!OrderConstants.STATUS_PAID.equals(order.getStatus())
                && !OrderConstants.STATUS_DELIVERING.equals(order.getStatus())
                && !OrderConstants.STATUS_COMPLETED.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不可申请退款");
        }

        Payment payment = paymentMapper.selectByOrderId(order.getId());
        if (payment == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "未找到支付记录");
        }

        Refund existing = refundMapper.selectByOrderId(order.getId());
        if (existing != null
                && (OrderConstants.REFUND_APPLYING.equals(existing.getStatus())
                || OrderConstants.REFUND_APPROVED.equals(existing.getStatus())
                || OrderConstants.REFUND_SUCCESS.equals(existing.getStatus()))) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "该订单已有退款申请，请勿重复提交");
        }

        BigDecimal refundable = order.getPayAmount()
                .subtract(order.getRefundedAmount() == null ? BigDecimal.ZERO : order.getRefundedAmount())
                .subtract(order.getRefundingAmount() == null ? BigDecimal.ZERO : order.getRefundingAmount());
        if (req.getRefundAmount().compareTo(refundable) > 0) {
            throw new BusinessException(ErrorCode.REFUND_AMOUNT_EXCEED, "退款金额超出可退额度");
        }

        LocalDateTime now = LocalDateTime.now();
        String refundNo = "R" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%06d", idGenerator.nextId() % 1000000);

        Refund refund = new Refund();
        refund.setId(idGenerator.nextId());
        refund.setRefundNo(refundNo);
        refund.setOrderId(order.getId());
        refund.setOrderNo(order.getOrderNo());
        refund.setPaymentId(payment.getId());
        refund.setUserId(userId);
        refund.setShopId(order.getShopId());
        refund.setRefundAmount(req.getRefundAmount());
        refund.setRefundType(req.getRefundType() == null ? OrderConstants.REFUND_TYPE_GOODS : req.getRefundType());
        refund.setReason(req.getReason() == null ? "" : req.getReason());
        refund.setStatus(OrderConstants.REFUND_APPLYING);
        refund.setCreatedTime(now);
        refundMapper.insert(refund);

        BigDecimal refunding = order.getRefundingAmount() == null ? BigDecimal.ZERO : order.getRefundingAmount();
        BigDecimal refunded = order.getRefundedAmount() == null ? BigDecimal.ZERO : order.getRefundedAmount();
        orderMapper.updateRefundAmounts(order.getId(), refunding.add(req.getRefundAmount()), refunded);

        if (req.getItems() != null && !req.getItems().isEmpty()) {
            List<RefundItem> refundItems = new ArrayList<>();
            for (ApplyRefundReq.RefundItemReq itemReq : req.getItems()) {
                OrderItem oi = orderItemMapper.selectById(itemReq.getOrderItemId());
                if (oi == null || !oi.getOrderId().equals(order.getId())) continue;

                RefundItem ri = new RefundItem();
                ri.setId(idGenerator.nextId());
                ri.setRefundId(refund.getId());
                ri.setOrderId(order.getId());
                ri.setOrderItemId(oi.getId());
                ri.setQuantity(itemReq.getQuantity() == null ? oi.getQuantity() : itemReq.getQuantity());
                ri.setAmount(oi.getUnitPrice().multiply(BigDecimal.valueOf(ri.getQuantity())));
                refundItems.add(ri);
            }
            if (!refundItems.isEmpty()) {
                refundItemMapper.batchInsert(refundItems);
                for (RefundItem ri : refundItems) {
                    orderItemMapper.updateRefundStatus(ri.getOrderItemId(), OrderConstants.ITEM_REFUND_APPLYING, refund.getId());
                }
            }
        }

        return toResp(refund);
    }

    @Override
    public RefundResp getDetail(Long userId, Long refundId) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "退款不存在");
        }
        if (!refund.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        return toResp(refund);
    }

    private RefundResp toResp(Refund r) {
        RefundResp resp = new RefundResp();
        resp.setId(r.getId());
        resp.setRefundNo(r.getRefundNo());
        resp.setOrderId(r.getOrderId());
        resp.setOrderNo(r.getOrderNo());
        resp.setRefundAmount(r.getRefundAmount());
        resp.setRefundType(r.getRefundType());
        resp.setReason(r.getReason());
        resp.setStatus(r.getStatus());
        resp.setRejectReason(r.getRejectReason());
        resp.setCreatedTime(r.getCreatedTime());
        resp.setAuditTime(r.getAuditTime());
        resp.setSuccessTime(r.getSuccessTime());
        return resp;
    }
}