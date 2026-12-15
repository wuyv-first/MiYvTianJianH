package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.OrderConstants;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.CreateOrderReq;
import com.miyvtianjianh.dto.req.PayOrderReq;
import com.miyvtianjianh.dto.req.QueryOrderPageReq;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;
import com.miyvtianjianh.dto.resp.PayOrderResp;
import com.miyvtianjianh.entity.OrderInfo;
import com.miyvtianjianh.entity.OrderItem;
import com.miyvtianjianh.entity.Payment;
import com.miyvtianjianh.entity.Product;
import com.miyvtianjianh.entity.Refund;
import com.miyvtianjianh.entity.UserAddress;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.mapper.OrderItemMapper;
import com.miyvtianjianh.mapper.OrderMapper;
import com.miyvtianjianh.mapper.PaymentMapper;
import com.miyvtianjianh.mapper.ProductMapper;
import com.miyvtianjianh.mapper.RefundMapper;
import com.miyvtianjianh.mapper.UserAddressMapper;
import com.miyvtianjianh.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final PaymentMapper paymentMapper;
    private final UserAddressMapper userAddressMapper;
    private final RefundMapper refundMapper;
    private final IdGenerator idGenerator;

    @Value("${order.auto-confirm-minutes:30}")
    private long autoConfirmMinutes;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResp create(Long userId, CreateOrderReq req) {
        List<Product> products = new ArrayList<>();
        Map<Long, Integer> qtyByProduct = new LinkedHashMap<>();
        Long shopId = null;

        for (CreateOrderReq.OrderItemReq item : req.getItems()) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null || p.getDeleted() != 0 || p.getStatus() != 1) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "商品不存在");
            }
            qtyByProduct.merge(p.getId(), item.getQuantity(), Integer::sum);
            if (p.getStock() < qtyByProduct.get(p.getId())) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, stockShortMessage(p.getName()));
            }
            if (shopId == null) shopId = p.getShopId();
            if (!shopId.equals(p.getShopId())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "商品必须来自同一门店");
            }
            if (!products.contains(p)) {
                products.add(p);
            }
        }

        for (Map.Entry<Long, Integer> entry : qtyByProduct.entrySet()) {
            Product p = products.stream()
                    .filter(it -> it.getId().equals(entry.getKey()))
                    .findFirst()
                    .orElse(null);
            int decr = productMapper.decrStock(entry.getKey(), entry.getValue(), p.getVersion());
            if (decr == 0) {
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, stockShortMessage(p.getName()));
            }
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        String orderNo = generateOrderNo();

        Map<Long, Product> productById = new LinkedHashMap<>();
        for (Product p : products) {
            productById.put(p.getId(), p);
        }

        for (CreateOrderReq.OrderItemReq itemReq : req.getItems()) {
            Product p = productById.get(itemReq.getProductId());

            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem oi = new OrderItem();
            oi.setId(idGenerator.nextId());
            oi.setOrderNo(orderNo);
            oi.setUserId(userId);
            oi.setShopId(p.getShopId());
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setProductImage(p.getImage());
            oi.setSpecSnapshot(itemReq.getProductSpec());
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(itemReq.getQuantity());
            oi.setSubtotal(subtotal);
            oi.setRefundStatus(OrderConstants.ITEM_REFUND_NONE);
            oi.setCommented(0);
            orderItems.add(oi);
        }

        BigDecimal payAmount = totalAmount;
        BigDecimal deliveryFee = req.getDeliveryType() == OrderConstants.DELIVERY_TYPE_DELIVERY
                ? new BigDecimal("5.00") : BigDecimal.ZERO;

        OrderInfo order = new OrderInfo();
        order.setId(idGenerator.nextId());
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setShopId(shopId);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setDeliveryFee(deliveryFee);
        order.setPayAmount(payAmount.add(deliveryFee));
        order.setDeliveryType(req.getDeliveryType());
        order.setAddressId(req.getAddressId());
        order.setRemark(req.getRemark() == null ? "" : req.getRemark());
        order.setAppointmentTime(req.getAppointmentTime() == null ? "" : req.getAppointmentTime());
        order.setIdempotentToken(UUID.randomUUID().toString().replace("-", ""));
        order.setStatus(OrderConstants.STATUS_PENDING);
        order.setExpireTime(now.plusMinutes(30));
        order.setCancelReason("");
        order.setStockReleased(0);
        order.setRefundedAmount(BigDecimal.ZERO);
        order.setRefundingAmount(BigDecimal.ZERO);
        order.setSoldCounted(0);

        if (req.getAddressId() != null) {
            UserAddress addr = userAddressMapper.selectByIdAndUser(req.getAddressId(), userId);
            if (addr != null) {
                order.setReceiverName(addr.getReceiverName());
                order.setReceiverPhoneCipher(addr.getPhoneCipher());
                order.setReceiverPhoneMask(addr.getPhoneMask());
                order.setReceiverAddress(addr.getRegion() + " " + addr.getDetail());
            }
        } else if (req.getReceiverName() != null) {
            order.setReceiverName(req.getReceiverName());
            order.setReceiverPhoneMask(maskPhone(req.getReceiverPhone()));
            order.setReceiverAddress(req.getReceiverAddress());
        }

        orderMapper.insert(order);

        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getId());
        }
        orderItemMapper.batchInsert(orderItems);

        return toDetailResp(order, orderItems);
    }

    @Override
    public OrderDetailResp getDetail(Long userId, Long orderId) {
        OrderInfo order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        return toDetailResp(order, items);
    }

    @Override
    public PageResult<OrderListItemResp> listPage(Long userId, QueryOrderPageReq req) {
        int offset = (req.getPageNum() - 1) * req.getPageSize();
        long total = orderMapper.countByUser(userId, req.getStatus());
        List<OrderInfo> orders = orderMapper.listPageByUser(userId, req.getStatus(), offset, req.getPageSize());

        List<OrderListItemResp> list = new ArrayList<>();
        for (OrderInfo o : orders) {
            List<OrderItem> items = orderItemMapper.listByOrderId(o.getId());
            OrderListItemResp resp = new OrderListItemResp();
            resp.setId(o.getId());
            resp.setOrderNo(o.getOrderNo());
            resp.setPayAmount(o.getPayAmount());
            resp.setStatus(o.getStatus());
            Refund refund = refundMapper.selectByOrderId(o.getId());
            if (refund != null) {
                resp.setRefundStatus(refund.getStatus());
            }
            resp.setCreatedTime(o.getCreatedTime());
            resp.setItems(toItemResps(items));
            list.add(resp);
        }
        return new PageResult<>(total, list, req.getPageNum(), req.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PayOrderResp pay(Long userId, PayOrderReq req) {
        OrderInfo order = orderMapper.selectByIdForUpdate(req.getOrderId());
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        if (!OrderConstants.STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "订单状态不允许支付");
        }
        if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "订单已超时关闭，请重新下单");
        }

        Payment existing = paymentMapper.selectActiveByOrderId(order.getId());
        if (existing != null) {
            paymentMapper.updateStatus(existing.getId(), OrderConstants.PAY_STATUS_SUCCESS,
                    "MOCK_TRADE_" + existing.getPayNo(), null);
            orderMapper.updateStatus(order.getId(), OrderConstants.STATUS_PAID,
                    OrderConstants.STATUS_PENDING, order.getVersion());
            OrderInfo patch = new OrderInfo();
            patch.setId(order.getId());
            patch.setVersion(order.getVersion() + 1);
            patch.setPayTime(LocalDateTime.now());
            orderMapper.updateById(patch);

            PayOrderResp resp = new PayOrderResp();
            resp.setOrderId(order.getId());
            resp.setOrderNo(order.getOrderNo());
            resp.setPayAmount(order.getPayAmount());
            resp.setChannel(existing.getChannel());
            resp.setPayStatus(OrderConstants.STATUS_PAID);
            resp.setPayUrl("mock://pay/" + existing.getPayNo());
            resp.setPayQrCode("MOCK_QR_" + existing.getPayNo());
            return resp;
        }

        LocalDateTime now = LocalDateTime.now();
        String payNo = "P" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + idGenerator.nextId() % 1000;

        Payment payment = new Payment();
        payment.setId(idGenerator.nextId());
        payment.setPayNo(payNo);
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(userId);
        payment.setChannel(req.getChannel());
        payment.setAmount(order.getPayAmount());
        payment.setStatus(OrderConstants.PAY_STATUS_SUCCESS);
        payment.setTradeNo("MOCK_TRADE_" + payNo);
        payment.setPayTime(now);
        payment.setExpireTime(now.plusMinutes(15));
        paymentMapper.insert(payment);

        orderMapper.updateStatus(order.getId(), OrderConstants.STATUS_PAID,
                OrderConstants.STATUS_PENDING, order.getVersion());

        OrderInfo update = new OrderInfo();
        update.setId(order.getId());
        update.setVersion(order.getVersion() + 1);
        update.setPayTime(now);
        orderMapper.updateById(update);

        PayOrderResp resp = new PayOrderResp();
        resp.setOrderId(order.getId());
        resp.setOrderNo(order.getOrderNo());
        resp.setPayAmount(order.getPayAmount());
        resp.setChannel(req.getChannel());
        resp.setPayStatus(OrderConstants.STATUS_PAID);
        resp.setPayUrl("mock://pay/" + payNo);
        resp.setPayQrCode("MOCK_QR_" + payNo);
        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResp cancel(Long userId, Long orderId, String reason) {
        OrderInfo order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        if (!OrderConstants.STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不允许取消");
        }

        int affected = orderMapper.updateStatus(orderId, OrderConstants.STATUS_CANCELLED,
                OrderConstants.STATUS_PENDING, order.getVersion());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.VERSION_CONFLICT);
        }

        orderMapper.updateById(buildForCancel(orderId, reason, order.getVersion() + 1));

        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        for (OrderItem oi : items) {
            productMapper.incrStock(oi.getProductId(), oi.getQuantity());
        }

        order.setStatus(OrderConstants.STATUS_CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason == null ? "" : reason);
        order.setStockReleased(1);
        return toDetailResp(order, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResp confirm(Long userId, Long orderId) {
        OrderInfo order = orderMapper.selectByIdForUpdate(orderId);
        if (order == null || order.getDeleted() != 0) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NO_PERMISSION);
        }
        if (!OrderConstants.STATUS_DELIVERING.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不允许确认收货");
        }

        int affected = orderMapper.updateStatus(orderId, OrderConstants.STATUS_COMPLETED,
                OrderConstants.STATUS_DELIVERING, order.getVersion());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.VERSION_CONFLICT);
        }

        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        order.setStatus(OrderConstants.STATUS_COMPLETED);
        return toDetailResp(order, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoConfirmTimeoutOrders() {
        LocalDateTime before = LocalDateTime.now().minusMinutes(autoConfirmMinutes);
        List<OrderInfo> orders = orderMapper.listDeliveringBefore(before, 200);
        int done = 0;
        for (OrderInfo o : orders) {
            if (orderMapper.autoConfirm(o.getId()) > 0) {
                done++;
                log.info("自动确认收货 orderId={}, orderNo={}", o.getId(), o.getOrderNo());
            }
        }
        return done;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int closeExpiredOrders() {
        List<OrderInfo> orders = orderMapper.listPendingExpired(LocalDateTime.now(), 200);
        int done = 0;
        for (OrderInfo o : orders) {
            if (orderMapper.closeExpired(o.getId()) > 0) {
                List<OrderItem> items = orderItemMapper.listByOrderId(o.getId());
                for (OrderItem oi : items) {
                    productMapper.incrStock(oi.getProductId(), oi.getQuantity());
                }
                done++;
                log.info("超时未支付自动取消 orderId={}, orderNo={}", o.getId(), o.getOrderNo());
            }
        }
        return done;
    }

    private OrderInfo buildForCancel(Long orderId, String reason, Integer version) {
        OrderInfo o = new OrderInfo();
        o.setId(orderId);
        o.setCancelTime(LocalDateTime.now());
        o.setCancelReason(reason == null ? "" : reason);
        o.setStockReleased(1);
        o.setVersion(version);
        return o;
    }

    private OrderDetailResp toDetailResp(OrderInfo o, List<OrderItem> items) {
        OrderDetailResp r = new OrderDetailResp();
        r.setId(o.getId());
        r.setOrderNo(o.getOrderNo());
        r.setShopId(o.getShopId());
        r.setTotalAmount(o.getTotalAmount());
        r.setDiscountAmount(o.getDiscountAmount());
        r.setDeliveryFee(o.getDeliveryFee());
        r.setPayAmount(o.getPayAmount());
        r.setDeliveryType(o.getDeliveryType());
        r.setStatus(o.getStatus());
        r.setReceiverName(o.getReceiverName());
        r.setReceiverPhoneMask(o.getReceiverPhoneMask());
        r.setReceiverAddress(o.getReceiverAddress());
        r.setAppointmentTime(o.getAppointmentTime());
        r.setRemark(o.getRemark());
        r.setExpireTime(o.getExpireTime());
        r.setPayTime(o.getPayTime());
        r.setCancelTime(o.getCancelTime());
        r.setCancelReason(o.getCancelReason());
        Refund refund = refundMapper.selectByOrderId(o.getId());
        if (refund != null) {
            r.setRefundStatus(refund.getStatus());
            r.setRefundAmount(refund.getRefundAmount());
        }
        r.setItems(toItemResps(items));
        return r;
    }

    private List<OrderDetailResp.OrderItemResp> toItemResps(List<OrderItem> items) {
        List<OrderDetailResp.OrderItemResp> list = new ArrayList<>();
        for (OrderItem oi : items) {
            OrderDetailResp.OrderItemResp r = new OrderDetailResp.OrderItemResp();
            r.setId(oi.getId());
            r.setProductId(oi.getProductId());
            r.setProductName(oi.getProductName());
            r.setProductImage(oi.getProductImage());
            r.setSpecSnapshot(oi.getSpecSnapshot());
            r.setUnitPrice(oi.getUnitPrice());
            r.setQuantity(oi.getQuantity());
            r.setSubtotal(oi.getSubtotal());
            r.setRefundStatus(oi.getRefundStatus());
            r.setCommented(oi.getCommented());
            list.add(r);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentSuccess(String payNo, String channelTradeNo, String callbackBody) {
        com.miyvtianjianh.entity.Payment payment = paymentMapper.selectByPayNo(payNo);
        if (payment == null) return;
        if (OrderConstants.PAY_STATUS_SUCCESS.equals(payment.getStatus())) return;

        paymentMapper.updateStatus(payment.getId(), OrderConstants.PAY_STATUS_SUCCESS,
                channelTradeNo, callbackBody);

        OrderInfo order = orderMapper.selectByIdForUpdate(payment.getOrderId());
        if (order == null) return;
        if (OrderConstants.STATUS_PAID.equals(order.getStatus())) return;

        orderMapper.updateStatus(order.getId(), OrderConstants.STATUS_PAID,
                OrderConstants.STATUS_PENDING, order.getVersion());

        OrderInfo update = new OrderInfo();
        update.setId(order.getId());
        update.setVersion(order.getVersion() + 1);
        update.setPayTime(LocalDateTime.now());
        orderMapper.updateById(update);
    }

    private String generateOrderNo() {
        return "O" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%06d", idGenerator.nextId() % 1000000);
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 11) return "";
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    private String stockShortMessage(String productName) {
        if (productName == null || productName.isEmpty()) {
            return "手慢了，这款甜品刚刚被抢光了，换一款试试吧～";
        }
        return "手慢了，「" + productName + "」刚刚被抢光了，换一款试试吧～";
    }
}