package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.OrderConstants;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.AdminCommentQueryReq;
import com.miyvtianjianh.dto.req.AdminOrderQueryReq;
import com.miyvtianjianh.dto.req.AdminProductQueryReq;
import com.miyvtianjianh.dto.req.AdminProductSaveReq;
import com.miyvtianjianh.dto.req.MerchantLoginReq;
import com.miyvtianjianh.dto.resp.AdminCommentResp;
import com.miyvtianjianh.dto.req.AdminCouponSaveReq;
import com.miyvtianjianh.dto.resp.AdminCouponResp;
import com.miyvtianjianh.dto.resp.AdminCustomerResp;
import com.miyvtianjianh.dto.resp.AdminDashboardResp;
import com.miyvtianjianh.dto.resp.AdminProductResp;
import com.miyvtianjianh.dto.resp.AdminProfileResp;
import com.miyvtianjianh.dto.resp.AdminStatsResp;
import com.miyvtianjianh.dto.resp.MerchantLoginResp;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;
import com.miyvtianjianh.dto.resp.RefundResp;
import com.miyvtianjianh.entity.Coupon;
import com.miyvtianjianh.entity.MerchantUser;
import com.miyvtianjianh.entity.OrderInfo;
import com.miyvtianjianh.entity.OrderItem;
import com.miyvtianjianh.entity.Product;
import com.miyvtianjianh.entity.ProductComment;
import com.miyvtianjianh.entity.Refund;
import com.miyvtianjianh.entity.User;
import com.miyvtianjianh.mapper.CategoryMapper;
import com.miyvtianjianh.mapper.CommentMapper;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.mapper.CouponMapper;
import com.miyvtianjianh.mapper.MerchantUserMapper;
import com.miyvtianjianh.mapper.OrderItemMapper;
import com.miyvtianjianh.mapper.OrderMapper;
import com.miyvtianjianh.mapper.PaymentMapper;
import com.miyvtianjianh.mapper.ProductMapper;
import com.miyvtianjianh.mapper.RefundItemMapper;
import com.miyvtianjianh.mapper.RefundMapper;
import com.miyvtianjianh.mapper.ServiceMessageMapper;
import com.miyvtianjianh.mapper.UserMapper;
import com.miyvtianjianh.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private static final String ADMIN_PWD_SALT = "miyu-admin-2026";

    private static final int LOW_STOCK_THRESHOLD = 200;

    private static final int DEFAULT_EMOTION_WEIGHT = 10;

    private static final List<String> EMOTION_TAGS =
            List.of("low", "tired", "anxious", "happy", "lonely", "daily");

    private final MerchantUserMapper merchantUserMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final RefundMapper refundMapper;
    private final PaymentMapper paymentMapper;
    private final RefundItemMapper refundItemMapper;
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final CouponMapper couponMapper;
    private final ServiceMessageMapper serviceMessageMapper;
    private final IdGenerator idGenerator;
    private final CategoryMapper categoryMapper;
    private final StringRedisTemplate redis;

    @Override
    public MerchantLoginResp login(MerchantLoginReq req) {
        String username = req.getUsername() == null ? "" : req.getUsername().trim();
        if (username.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "用户名或密码错误");
        }
        MerchantUser u = merchantUserMapper.selectByUsername(username);
        if (u == null || u.getStatus() != 1) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "用户名或密码错误");
        }
        String hashed = DigestUtils.md5DigestAsHex((req.getPassword() + ADMIN_PWD_SALT).getBytes(StandardCharsets.UTF_8));
        if (!hashed.equals(u.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "用户名或密码错误");
        }
        merchantUserMapper.updateLastLoginTime(u.getId());

        String token = "MADMIN_" + UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set("admin:token:" + token,
                u.getId() + ":" + u.getShopId() + ":" + u.getRole(), 7, TimeUnit.DAYS);

        MerchantLoginResp resp = new MerchantLoginResp();
        resp.setUserId(u.getId());
        resp.setShopId(u.getShopId());
        resp.setUsername(u.getUsername());
        resp.setRealName(u.getRealName());
        resp.setRole(u.getRole());
        resp.setAccessToken(token);
        resp.setExpiresIn(7L * 24 * 60 * 60);
        return resp;
    }

    @Override
    public AdminProfileResp getProfile(Long userId) {
        MerchantUser u = merchantUserMapper.selectById(userId);
        if (u == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return toProfileResp(u);
    }

    @Override
    public AdminProfileResp updateProfile(Long userId, String realName) {
        MerchantUser u = merchantUserMapper.selectById(userId);
        if (u == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        String name = realName == null ? "" : realName.trim();
        if (name.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "姓名不能为空");
        }
        merchantUserMapper.updateProfile(userId, name);
        u.setRealName(name);
        return toProfileResp(u);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        MerchantUser u = merchantUserMapper.selectById(userId);
        if (u == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        String oldHashed = DigestUtils.md5DigestAsHex((oldPassword + ADMIN_PWD_SALT).getBytes(StandardCharsets.UTF_8));
        if (!oldHashed.equals(u.getPasswordHash())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "新密码长度不能少于6位");
        }
        String newHashed = DigestUtils.md5DigestAsHex((newPassword + ADMIN_PWD_SALT).getBytes(StandardCharsets.UTF_8));
        merchantUserMapper.updatePassword(userId, newHashed);
    }

    @Override
    public void logout(String token) {
        if (token == null || !token.startsWith("MADMIN_")) {
            return;
        }
        redis.delete("admin:token:" + token);
    }

    private AdminProfileResp toProfileResp(MerchantUser u) {
        AdminProfileResp resp = new AdminProfileResp();
        resp.setUserId(u.getId());
        resp.setShopId(u.getShopId());
        resp.setUsername(u.getUsername());
        resp.setRealName(u.getRealName());
        resp.setRole(u.getRole());
        resp.setStatus(u.getStatus());
        resp.setLastLoginTime(u.getLastLoginTime());
        resp.setCreatedTime(u.getCreatedTime());
        return resp;
    }

    @Override
    public AdminDashboardResp dashboard(Long shopId) {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);

        long todayCount = orderMapper.countTodayByShop(shopId, todayStart, todayEnd);
        BigDecimal todaySales = orderMapper.sumTodaySalesByShop(shopId, todayStart, todayEnd);
        long monthCount = orderMapper.countMonthByShop(shopId, monthStart);
        BigDecimal monthSales = orderMapper.sumMonthSalesByShop(shopId, monthStart);
        long pendingRefund = refundMapper.countByShop(shopId, OrderConstants.REFUND_APPLYING);
        long lowStock = productMapper.countLowStockByShop(shopId, LOW_STOCK_THRESHOLD);

        AdminDashboardResp resp = new AdminDashboardResp();
        resp.setTodayOrderCount(todayCount);
        resp.setTodaySalesAmount(todaySales);
        resp.setMonthOrderCount(monthCount);
        resp.setMonthSalesAmount(monthSales);
        resp.setPendingRefundCount(pendingRefund);
        resp.setLowStockProductCount(lowStock);
        return resp;
    }

    @Override
    public PageResult<OrderListItemResp> listOrders(Long shopId, AdminOrderQueryReq req) {
        int offset = (req.getPageNum() - 1) * req.getPageSize();
        LocalDate day = parseDate(req.getDate());
        LocalDateTime start = day == null ? null : LocalDateTime.of(day, LocalTime.MIN);
        LocalDateTime end = day == null ? null : LocalDateTime.of(day.plusDays(1), LocalTime.MIN);
        long total = orderMapper.countByShop(shopId, req.getStatus(), req.getKeyword(), start, end);
        List<OrderInfo> orders = orderMapper.listPageByShop(shopId, req.getStatus(), req.getKeyword(),
                start, end, offset, req.getPageSize());

        List<OrderListItemResp> list = new ArrayList<>();
        for (OrderInfo o : orders) {
            List<OrderItem> items = orderItemMapper.listByOrderId(o.getId());
            OrderListItemResp resp = new OrderListItemResp();
            resp.setId(o.getId());
            resp.setOrderNo(o.getOrderNo());
            resp.setPayAmount(o.getPayAmount());
            resp.setStatus(o.getStatus());
            resp.setCreatedTime(o.getCreatedTime());
            List<OrderDetailResp.OrderItemResp> itemResps = new ArrayList<>();
            for (OrderItem oi : items) {
                OrderDetailResp.OrderItemResp ir = new OrderDetailResp.OrderItemResp();
                ir.setId(oi.getId());
                ir.setProductId(oi.getProductId());
                ir.setProductName(oi.getProductName());
                ir.setProductImage(oi.getProductImage());
                ir.setUnitPrice(oi.getUnitPrice());
                ir.setQuantity(oi.getQuantity());
                ir.setSubtotal(oi.getSubtotal());
                itemResps.add(ir);
            }
            resp.setItems(itemResps);
            list.add(resp);
        }
        return new PageResult<>(total, list, req.getPageNum(), req.getPageSize());
    }

    @Override
    public OrderDetailResp getOrderDetail(Long shopId, Long orderId) {
        OrderInfo order = orderMapper.selectById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        return buildDetail(order, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResp shipOrder(Long shopId, Long orderId) {
        OrderInfo order = orderMapper.selectById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!OrderConstants.STATUS_PAID.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不可发货");
        }
        int affected = orderMapper.updateStatus(orderId, OrderConstants.STATUS_DELIVERING,
                OrderConstants.STATUS_PAID, order.getVersion());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.VERSION_CONFLICT);
        }
        order.setStatus(OrderConstants.STATUS_DELIVERING);
        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        return buildDetail(order, items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderDetailResp completeOrder(Long shopId, Long orderId) {
        OrderInfo order = orderMapper.selectById(orderId);
        if (order == null || !order.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        if (!OrderConstants.STATUS_DELIVERING.equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不可完成");
        }
        int affected = orderMapper.updateStatus(orderId, OrderConstants.STATUS_COMPLETED,
                OrderConstants.STATUS_DELIVERING, order.getVersion());
        if (affected == 0) {
            throw new BusinessException(ErrorCode.VERSION_CONFLICT);
        }
        order.setStatus(OrderConstants.STATUS_COMPLETED);
        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        return buildDetail(order, items);
    }

    @Override
    public PageResult<RefundResp> listRefunds(Long shopId, String status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        long total = refundMapper.countByShop(shopId, status);
        List<Refund> refunds = refundMapper.listPageByShop(shopId, status, offset, pageSize);
        List<RefundResp> list = new ArrayList<>();
        for (Refund r : refunds) {
            list.add(toRefundResp(r));
        }
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundResp auditRefund(Long shopId, Long refundId, boolean approve, String rejectReason) {
        Refund refund = refundMapper.selectById(refundId);
        if (refund == null || !refund.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "退款不存在");
        }
        if (!OrderConstants.REFUND_APPLYING.equals(refund.getStatus())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "当前状态不可审核");
        }
        if (approve) {
            OrderInfo target = orderMapper.selectById(refund.getOrderId());
            if (target != null && OrderConstants.STATUS_COMPLETED.equals(target.getStatus())) {
                throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "订单已制作完成，不可退款，请驳回");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        Refund update = new Refund();
        update.setId(refundId);
        update.setVersion(refund.getVersion());
        update.setAuditTime(now);
        if (approve) {
            update.setStatus(OrderConstants.REFUND_SUCCESS);
            update.setSuccessTime(now);
            update.setChannelRefundNo("MOCK_REFUND_" + refund.getRefundNo());
        } else {
            update.setStatus(OrderConstants.REFUND_REJECTED);
            update.setRejectReason(rejectReason == null ? "" : rejectReason);
        }
        refundMapper.updateById(update);

        if (approve) {
            OrderInfo order = orderMapper.selectById(refund.getOrderId());
            if (order != null) {
                BigDecimal refunded = order.getRefundedAmount() == null ? BigDecimal.ZERO : order.getRefundedAmount();
                BigDecimal refunding = order.getRefundingAmount() == null ? BigDecimal.ZERO : order.getRefundingAmount();
                BigDecimal newRefunding = refunding.subtract(refund.getRefundAmount()).max(BigDecimal.ZERO);
                BigDecimal newRefunded = refunded.add(refund.getRefundAmount());
                orderMapper.updateRefundAmounts(order.getId(), newRefunding, newRefunded);
                if (newRefunded.compareTo(order.getPayAmount()) >= 0) {
                    int closed = orderMapper.closeByRefund(order.getId(), "全额退款订单关闭");
                    if (closed > 0) {
                        List<OrderItem> orderItems = orderItemMapper.listByOrderId(order.getId());
                        for (OrderItem oi : orderItems) {
                            productMapper.incrStock(oi.getProductId(), oi.getQuantity());
                        }
                    }
                }
            }
            paymentMapper.updateRefundStatus(refund.getPaymentId(), OrderConstants.PAY_STATUS_REFUNDED,
                    "MOCK_REFUND_" + refund.getRefundNo());
            List<com.miyvtianjianh.entity.RefundItem> refundItems = refundItemMapper.listByRefundId(refundId);
            for (com.miyvtianjianh.entity.RefundItem ri : refundItems) {
                orderItemMapper.updateRefundStatus(ri.getOrderItemId(), OrderConstants.ITEM_REFUND_APPROVED, refundId);
            }
        } else {
            List<com.miyvtianjianh.entity.RefundItem> refundItems = refundItemMapper.listByRefundId(refundId);
            for (com.miyvtianjianh.entity.RefundItem ri : refundItems) {
                orderItemMapper.updateRefundStatus(ri.getOrderItemId(), OrderConstants.ITEM_REFUND_NONE, null);
            }
            OrderInfo order = orderMapper.selectById(refund.getOrderId());
            if (order != null) {
                BigDecimal refunding = order.getRefundingAmount() == null ? BigDecimal.ZERO : order.getRefundingAmount();
                BigDecimal newRefunding = refunding.subtract(refund.getRefundAmount()).max(BigDecimal.ZERO);
                BigDecimal refunded = order.getRefundedAmount() == null ? BigDecimal.ZERO : order.getRefundedAmount();
                orderMapper.updateRefundAmounts(order.getId(), newRefunding, refunded);
            }
        }

        refund.setStatus(update.getStatus());
        refund.setAuditTime(now);
        refund.setRejectReason(update.getRejectReason());
        refund.setSuccessTime(update.getSuccessTime());
        return toRefundResp(refund);
    }

    private OrderDetailResp buildDetail(OrderInfo o, List<OrderItem> items) {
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
        r.setRemark(o.getRemark());
        r.setExpireTime(o.getExpireTime());
        r.setPayTime(o.getPayTime());
        r.setCancelTime(o.getCancelTime());
        r.setCancelReason(o.getCancelReason());
        List<OrderDetailResp.OrderItemResp> itemResps = new ArrayList<>();
        for (OrderItem oi : items) {
            OrderDetailResp.OrderItemResp ir = new OrderDetailResp.OrderItemResp();
            ir.setId(oi.getId());
            ir.setProductId(oi.getProductId());
            ir.setProductName(oi.getProductName());
            ir.setProductImage(oi.getProductImage());
            ir.setSpecSnapshot(oi.getSpecSnapshot());
            ir.setUnitPrice(oi.getUnitPrice());
            ir.setQuantity(oi.getQuantity());
            ir.setSubtotal(oi.getSubtotal());
            ir.setRefundStatus(oi.getRefundStatus());
            ir.setCommented(oi.getCommented());
            itemResps.add(ir);
        }
        r.setItems(itemResps);
        return r;
    }

    private RefundResp toRefundResp(Refund r) {
        RefundResp resp = new RefundResp();
        resp.setId(r.getId());
        resp.setRefundNo(r.getRefundNo());
        resp.setOrderId(r.getOrderId());
        resp.setOrderNo(r.getOrderNo());
        resp.setRefundAmount(r.getRefundAmount());
        resp.setRefundType(r.getRefundType());
        resp.setReason(r.getReason());
        resp.setStatus(r.getStatus());
        resp.setOrderStatus(r.getOrderStatus());
        resp.setRejectReason(r.getRejectReason());
        resp.setCreatedTime(r.getCreatedTime());
        resp.setAuditTime(r.getAuditTime());
        resp.setSuccessTime(r.getSuccessTime());
        return resp;
    }

    @Override
    public PageResult<AdminCommentResp> listComments(Long shopId, AdminCommentQueryReq req) {
        int pageNum = req.getPageNum() == null || req.getPageNum() < 1 ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null || req.getPageSize() < 1 ? 10 : req.getPageSize();
        int offset = (pageNum - 1) * pageSize;
        long total = commentMapper.countByShop(shopId, req.getStatus(), req.getStar(), req.getKeyword());
        List<ProductComment> comments = commentMapper.listByShop(shopId, req.getStatus(), req.getStar(),
                req.getKeyword(), offset, pageSize);
        List<AdminCommentResp> list = new ArrayList<>();
        for (ProductComment c : comments) {
            list.add(toCommentResp(c));
        }
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    @Override
    public long countPendingComments(Long shopId) {
        return commentMapper.countPendingByShop(shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminCommentResp auditComment(Long shopId, Long commentId, boolean approve) {
        ProductComment c = requireComment(shopId, commentId);
        if (c.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_INVALID, "该评价已审核");
        }
        commentMapper.updateStatus(commentId, approve ? 1 : 2);
        c.setStatus(approve ? 1 : 2);
        return toCommentResp(c);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminCommentResp replyComment(Long shopId, Long commentId, String reply) {
        ProductComment c = requireComment(shopId, commentId);
        String text = reply == null ? "" : reply.trim();
        if (text.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "回复内容不能为空");
        }
        if (text.length() > 500) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "回复内容不能超过500字");
        }
        commentMapper.updateReply(commentId, text);
        c.setMerchantReply(text);
        c.setReplyTime(LocalDateTime.now());
        return toCommentResp(c);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminCommentResp toggleTopComment(Long shopId, Long commentId, boolean top) {
        ProductComment c = requireComment(shopId, commentId);
        commentMapper.updateTop(commentId, top ? 1 : 0);
        c.setIsTop(top ? 1 : 0);
        return toCommentResp(c);
    }

    private ProductComment requireComment(Long shopId, Long commentId) {
        ProductComment c = commentMapper.selectById(commentId);
        if (c == null || !c.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评价不存在");
        }
        return c;
    }

    private AdminCommentResp toCommentResp(ProductComment c) {
        AdminCommentResp resp = new AdminCommentResp();
        resp.setId(c.getId());
        resp.setOrderItemId(c.getOrderItemId());
        resp.setOrderId(c.getOrderId());
        resp.setUserId(c.getUserId());
        resp.setProductId(c.getProductId());
        resp.setStar(c.getStar());
        resp.setContent(c.getContent());
        resp.setEmotionTag(c.getEmotionTag());
        resp.setLikeCount(c.getLikeCount());
        resp.setIsAnonymous(c.getIsAnonymous());
        resp.setMerchantReply(c.getMerchantReply());
        resp.setReplyTime(c.getReplyTime());
        resp.setIsTop(c.getIsTop());
        resp.setStatus(c.getStatus());
        resp.setCreatedTime(c.getCreatedTime());

        if (c.getIsAnonymous() != null && c.getIsAnonymous() == 1) {
            resp.setUserMask("匿名顾客");
            resp.setNickname("匿名顾客");
        } else {
            User u = userMapper.selectById(c.getUserId());
            if (u != null) {
                resp.setNickname(u.getNickname());
                resp.setAvatar(u.getAvatar());
                resp.setUserMask(maskPhone(u.getPhoneMask()));
            } else {
                resp.setUserMask("顾客");
            }
        }

        OrderInfo order = orderMapper.selectById(c.getOrderId());
        if (order != null) {
            resp.setOrderNo(order.getOrderNo());
        }
        Product p = productMapper.selectById(c.getProductId());
        if (p != null) {
            resp.setProductName(p.getName());
            resp.setProductImage(p.getImage());
        }
        return resp;
    }

    private String maskPhone(String mask) {
        if (mask == null || mask.isEmpty()) return "";
        return mask;
    }

    @Override
    public PageResult<AdminProductResp> listProducts(Long shopId, AdminProductQueryReq req) {
        int pageNum = req.getPageNum() == null || req.getPageNum() < 1 ? 1 : req.getPageNum();
        int pageSize = req.getPageSize() == null || req.getPageSize() < 1 ? 10 : req.getPageSize();
        int threshold = req.getThreshold() == null || req.getThreshold() < 0 ? 10 : req.getThreshold();
        int offset = (pageNum - 1) * pageSize;

        long total = productMapper.countAdminPage(shopId, req.getKeyword(), req.getStatus(),
                req.getLowStock(), threshold);
        List<Product> products = productMapper.listAdminPage(shopId, req.getKeyword(), req.getStatus(),
                req.getLowStock(), threshold, offset, pageSize);

        List<AdminProductResp> list = new ArrayList<>();
        for (Product p : products) {
            list.add(toProductResp(p, threshold));
        }
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminProductResp updateProductStock(Long shopId, Long productId, int stock) {
        if (stock < 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "库存不能为负数");
        }
        Product p = productMapper.selectById(productId);
        if (p == null || !p.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        productMapper.updateStock(productId, shopId, stock);
        p.setStock(stock);
        return toProductResp(p, LOW_STOCK_THRESHOLD);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminProductResp createProduct(Long shopId, AdminProductSaveReq req) {
        validateProduct(shopId, req, null);

        Product p = new Product();
        p.setId(idGenerator.nextId());
        p.setShopId(shopId);
        p.setName(req.getName().trim());
        p.setCategoryId(req.getCategoryId());
        p.setPrice(req.getPrice());
        p.setStock(req.getStock());
        p.setImage(req.getImage() == null ? "" : req.getImage().trim());
        p.setDescription(req.getDescription() == null ? "" : req.getDescription().trim());
        p.setHealingDesc(req.getHealingDesc() == null ? "" : req.getHealingDesc().trim());
        p.setStatus(req.getStatus() == null ? 1 : (req.getStatus() == 0 ? 0 : 1));
        p.setEmotionTags(joinEmotionTags(req.getEmotionTags()));
        productMapper.insertProduct(p);
        syncEmotionTags(shopId, p.getId(), req.getEmotionTags());
        return toProductResp(p, LOW_STOCK_THRESHOLD);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminProductResp updateProduct(Long shopId, Long productId, AdminProductSaveReq req) {
        Product exist = productMapper.selectById(productId);
        if (exist == null || !exist.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        validateProduct(shopId, req, productId);

        exist.setName(req.getName().trim());
        exist.setCategoryId(req.getCategoryId());
        exist.setPrice(req.getPrice());
        exist.setStock(req.getStock());
        exist.setImage(req.getImage() == null ? "" : req.getImage().trim());
        exist.setDescription(req.getDescription() == null ? "" : req.getDescription().trim());
        exist.setHealingDesc(req.getHealingDesc() == null ? "" : req.getHealingDesc().trim());
        if (req.getStatus() != null) {
            exist.setStatus(req.getStatus() == 0 ? 0 : 1);
        }
        exist.setEmotionTags(joinEmotionTags(req.getEmotionTags()));
        productMapper.updateProduct(exist);
        syncEmotionTags(shopId, productId, req.getEmotionTags());
        return toProductResp(exist, LOW_STOCK_THRESHOLD);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AdminProductResp toggleProductStatus(Long shopId, Long productId, boolean online) {
        Product p = productMapper.selectById(productId);
        if (p == null || !p.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        int status = online ? 1 : 0;
        productMapper.updateStatus(productId, shopId, status);
        p.setStatus(status);
        return toProductResp(p, LOW_STOCK_THRESHOLD);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProduct(Long shopId, Long productId) {
        Product p = productMapper.selectById(productId);
        if (p == null || !p.getShopId().equals(shopId)) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        int sold = p.getSoldCount() == null ? 0 : p.getSoldCount();
        if (sold > 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID,
                    "该商品已有 " + sold + " 笔成交记录，不可删除，请改用下架");
        }
        productMapper.softDelete(productId, shopId);
        productMapper.deleteEmotions(productId);
    }

    private void validateProduct(Long shopId, AdminProductSaveReq req, Long excludeId) {
        if (categoryMapper.selectByIdAndShop(req.getCategoryId(), shopId) == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "商品分类不存在");
        }
        if (productMapper.countByName(shopId, req.getName().trim(), excludeId) > 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "已存在同名商品");
        }
        if (req.getEmotionTags() != null) {
            for (String tag : req.getEmotionTags()) {
                if (!EMOTION_TAGS.contains(tag)) {
                    throw new BusinessException(ErrorCode.PARAM_INVALID, "心情标签不在允许范围内：" + tag);
                }
            }
        }
    }

    private String joinEmotionTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        List<String> distinct = new ArrayList<>();
        for (String tag : tags) {
            String v = tag == null ? "" : tag.trim();
            if (!v.isEmpty() && !distinct.contains(v)) distinct.add(v);
        }
        return String.join(",", distinct);
    }

    private void syncEmotionTags(Long shopId, Long productId, List<String> tags) {
        Map<String, Integer> keepWeights = new HashMap<>();
        for (Map<String, Object> row : productMapper.listEmotionWeights(productId)) {
            Object tag = row.get("emotionTag");
            Object weight = row.get("weight");
            if (tag != null) {
                keepWeights.put(String.valueOf(tag), weight == null ? DEFAULT_EMOTION_WEIGHT : ((Number) weight).intValue());
            }
        }
        productMapper.deleteEmotions(productId);
        if (tags == null || tags.isEmpty()) return;
        for (String tag : tags) {
            String v = tag == null ? "" : tag.trim();
            if (v.isEmpty() || !EMOTION_TAGS.contains(v)) continue;
            int weight = keepWeights.getOrDefault(v, DEFAULT_EMOTION_WEIGHT);
            productMapper.insertEmotion(idGenerator.nextId(), productId, shopId, v, weight);
        }
    }

    @Override
    public PageResult<AdminCouponResp> listCoupons(Long shopId, int pageNum, int pageSize) {
        int page = pageNum < 1 ? 1 : pageNum;
        int size = pageSize < 1 ? 10 : pageSize;
        int offset = (page - 1) * size;
        long total = couponMapper.countAdminAll();
        List<Coupon> coupons = couponMapper.listAdminPage(offset, size);

        List<AdminCouponResp> list = new ArrayList<>();
        for (Coupon c : coupons) {
            AdminCouponResp resp = new AdminCouponResp();
            resp.setId(c.getId());
            resp.setName(c.getName());
            resp.setThresholdAmount(c.getThresholdAmount());
            resp.setReduceAmount(c.getReduceAmount());
            resp.setTotalStock(c.getTotalStock());
            resp.setIssuedCount(c.getIssuedCount());
            resp.setPerUserLimit(c.getPerUserLimit());
            resp.setRemainStock(c.getTotalStock() == null || c.getTotalStock() == 0
                    ? -1
                    : Math.max(0, c.getTotalStock() - (c.getIssuedCount() == null ? 0 : c.getIssuedCount())));
            resp.setValidFrom(c.getValidFrom());
            resp.setValidTo(c.getValidTo());
            resp.setStatus(c.getStatus());
            list.add(resp);
        }
        return new PageResult<>(total, list, page, size);
    }

    @Override
    @Transactional
    public AdminCouponResp createCoupon(Long shopId, AdminCouponSaveReq req) {
        validateCoupon(req, true);

        Coupon c = new Coupon();
        c.setId(idGenerator.nextId());
        c.setName(req.getName().trim());
        c.setThresholdAmount(req.getThresholdAmount() == null ? BigDecimal.ZERO : req.getThresholdAmount());
        c.setReduceAmount(req.getReduceAmount());
        c.setTotalStock(req.getTotalStock() == null ? 0 : req.getTotalStock());
        c.setIssuedCount(0);
        c.setPerUserLimit(req.getPerUserLimit() == null || req.getPerUserLimit() < 1 ? 1 : req.getPerUserLimit());
        c.setValidFrom(req.getValidFrom());
        c.setValidTo(req.getValidTo());
        c.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        c.setVersion(0);
        c.setDeleted(0L);
        LocalDateTime now = LocalDateTime.now();
        c.setCreatedTime(now);
        c.setUpdatedTime(now);
        couponMapper.insertCoupon(c);
        return toCouponResp(c);
    }

    @Override
    @Transactional
    public AdminCouponResp updateCoupon(Long shopId, Long couponId, AdminCouponSaveReq req) {
        Coupon c = couponMapper.selectAdminById(couponId);
        if (c == null) throw new BusinessException(ErrorCode.PARAM_INVALID, "优惠券不存在");
        validateCoupon(req, false);

        Integer issued = c.getIssuedCount() == null ? 0 : c.getIssuedCount();
        Integer total = req.getTotalStock() == null ? 0 : req.getTotalStock();
        if (total != 0 && total < issued) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "发放总量不能小于已领取数量 " + issued);
        }

        c.setName(req.getName().trim());
        c.setThresholdAmount(req.getThresholdAmount() == null ? BigDecimal.ZERO : req.getThresholdAmount());
        c.setReduceAmount(req.getReduceAmount());
        c.setTotalStock(total);
        c.setPerUserLimit(req.getPerUserLimit() == null || req.getPerUserLimit() < 1 ? 1 : req.getPerUserLimit());
        c.setValidFrom(req.getValidFrom());
        c.setValidTo(req.getValidTo());
        if (req.getStatus() != null) c.setStatus(req.getStatus());
        couponMapper.updateCoupon(c);
        return toCouponResp(c);
    }

    @Override
    @Transactional
    public AdminCouponResp toggleCouponStatus(Long shopId, Long couponId, boolean online) {
        Coupon c = couponMapper.selectAdminById(couponId);
        if (c == null) throw new BusinessException(ErrorCode.PARAM_INVALID, "优惠券不存在");
        couponMapper.updateCouponStatus(couponId, online ? 1 : 0);
        c.setStatus(online ? 1 : 0);
        return toCouponResp(c);
    }
    @Override
    @Transactional
    public void deleteCoupon(Long shopId, Long couponId) {
        Coupon c = couponMapper.selectAdminById(couponId);
        if (c == null) throw new BusinessException(ErrorCode.PARAM_INVALID, "优惠券不存在");
        couponMapper.softDeleteCoupon(couponId, System.currentTimeMillis());
    }

    private void validateCoupon(AdminCouponSaveReq req, boolean isCreate) {
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请填写优惠券名称");
        }
        if (req.getName().trim().length() > 50) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "优惠券名称不能超过 50 个字符");
        }
        if (req.getReduceAmount() == null || req.getReduceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "减免金额必须大于 0");
        }
        if (req.getThresholdAmount() != null && req.getThresholdAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "使用门槛不能为负数");
        }
        if (req.getThresholdAmount() != null && req.getReduceAmount() != null
                && req.getThresholdAmount().compareTo(req.getReduceAmount()) < 0
                && req.getThresholdAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "使用门槛不应低于减免金额");
        }
        if (req.getTotalStock() != null && req.getTotalStock() < 0) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "发放总量不能为负数，0 表示不限量");
        }
        if (req.getPerUserLimit() != null && req.getPerUserLimit() < 1) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "每人限领张数至少为 1");
        }
        if (req.getValidFrom() == null || req.getValidTo() == null) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "请设置有效期");
        }
        if (!req.getValidTo().isAfter(req.getValidFrom())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "失效时间必须晚于生效时间");
        }
    }

    private AdminCouponResp toCouponResp(Coupon c) {
        AdminCouponResp resp = new AdminCouponResp();
        resp.setId(c.getId());
        resp.setName(c.getName());
        resp.setThresholdAmount(c.getThresholdAmount());
        resp.setReduceAmount(c.getReduceAmount());
        resp.setTotalStock(c.getTotalStock());
        resp.setIssuedCount(c.getIssuedCount());
        resp.setPerUserLimit(c.getPerUserLimit());
        resp.setRemainStock(c.getTotalStock() == null || c.getTotalStock() == 0
                ? -1
                : Math.max(0, c.getTotalStock() - (c.getIssuedCount() == null ? 0 : c.getIssuedCount())));
        resp.setValidFrom(c.getValidFrom());
        resp.setValidTo(c.getValidTo());
        resp.setStatus(c.getStatus());
        return resp;
    }
    @Override
    public PageResult<AdminCustomerResp> listCustomers(Long shopId, int pageNum, int pageSize) {
        int page = pageNum < 1 ? 1 : pageNum;
        int size = pageSize < 1 ? 10 : pageSize;
        int offset = (page - 1) * size;
        long total = orderMapper.countCustomersByShop(shopId);
        List<java.util.Map<String, Object>> rows = orderMapper.listCustomersByShop(shopId, offset, size);

        java.util.Map<Long, long[]> msgStat = new java.util.HashMap<>();
        for (java.util.Map<String, Object> row : serviceMessageMapper.listConversations(shopId)) {
            Long uid = toLong(row.get("user_id"));
            if (uid == null) continue;
            msgStat.put(uid, new long[]{toLong(row.get("message_count")), toLong(row.get("unread_count"))});
        }

        List<AdminCustomerResp> list = new ArrayList<>();
        for (java.util.Map<String, Object> row : rows) {
            Long userId = toLong(row.get("user_id"));
            AdminCustomerResp resp = new AdminCustomerResp();
            resp.setUserId(userId);
            resp.setOrderCount(toLong(row.get("order_count")));
            resp.setTotalSpend(toDecimal(row.get("total_spend")));
            resp.setLastOrderTime(toDateTime(row.get("last_order_time")));
            long[] stat = userId == null ? null : msgStat.get(userId);
            resp.setMessageCount(stat == null ? 0L : stat[0]);
            resp.setUnreadCount(stat == null ? 0L : stat[1]);
            User u = userId == null ? null : userMapper.selectById(userId);
            if (u != null) {
                resp.setNickname(u.getNickname());
                resp.setAvatar(u.getAvatar());
                resp.setPhoneMask(u.getPhoneMask());
            } else {
                resp.setNickname("顾客");
            }
            list.add(resp);
        }
        return new PageResult<>(total, list, page, size);
    }

    @Override
    public AdminStatsResp stats(Long shopId, int days) {
        int span = days < 1 || days > 90 ? 7 : days;
        LocalDate from = LocalDate.now().minusDays(span - 1);
        LocalDateTime start = LocalDateTime.of(from, LocalTime.MIN);

        AdminStatsResp resp = new AdminStatsResp();

        List<java.util.Map<String, Object>> dailyRows = orderMapper.sumDailyByShop(shopId, start);
        java.util.Map<String, AdminStatsResp.DayPoint> byDate = new java.util.HashMap<>();
        for (java.util.Map<String, Object> row : dailyRows) {
            AdminStatsResp.DayPoint point = new AdminStatsResp.DayPoint();
            point.setDate(String.valueOf(row.get("d")));
            point.setOrderCount(toLong(row.get("cnt")));
            point.setRevenue(toDecimal(row.get("amount")));
            byDate.put(point.getDate(), point);
        }

        List<AdminStatsResp.DayPoint> daily = new ArrayList<>();
        for (int i = 0; i < span; i++) {
            String key = from.plusDays(i).toString();
            AdminStatsResp.DayPoint point = byDate.get(key);
            if (point == null) {
                point = new AdminStatsResp.DayPoint();
                point.setDate(key);
                point.setOrderCount(0L);
                point.setRevenue(BigDecimal.ZERO);
            }
            daily.add(point);
        }
        resp.setDaily(daily);

        List<java.util.Map<String, Object>> rankRows = orderMapper.rankProductsByShop(shopId, start, 8);
        List<AdminStatsResp.RankItem> rank = new ArrayList<>();
        for (java.util.Map<String, Object> row : rankRows) {
            AdminStatsResp.RankItem item = new AdminStatsResp.RankItem();
            item.setName(String.valueOf(row.get("name")));
            item.setQuantity(toLong(row.get("qty")));
            item.setAmount(toDecimal(row.get("amount")));
            rank.add(item);
        }
        resp.setProductRank(rank);

        BigDecimal revenue = orderMapper.sumRevenueByShop(shopId, start);
        long orderCount = orderMapper.countPaidByShop(shopId, start);
        resp.setTotalRevenue(revenue);
        resp.setTotalOrderCount(orderCount);
        resp.setAvgOrderAmount(orderCount > 0
                ? revenue.divide(BigDecimal.valueOf(orderCount), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO);
        return resp;
    }

    private AdminProductResp toProductResp(Product p, int threshold) {
        AdminProductResp resp = new AdminProductResp();
        resp.setId(p.getId());
        resp.setName(p.getName());
        resp.setImage(p.getImage());
        resp.setPrice(p.getPrice());
        resp.setStock(p.getStock());
        resp.setSoldCount(p.getSoldCount());
        resp.setScoreAvg(p.getScoreAvg());
        resp.setStatus(p.getStatus());
        resp.setCategoryId(p.getCategoryId());
        resp.setDescription(p.getDescription());
        resp.setHealingDesc(p.getHealingDesc());
        resp.setEmotionTags(p.getEmotionTags());
        resp.setLowStock(p.getStock() != null && p.getStock() <= threshold);
        resp.setUpdatedTime(p.getUpdatedTime());
        return resp;
    }

    private Long toLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        return Long.parseLong(String.valueOf(v));
    }

    private BigDecimal toDecimal(Object v) {
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal) return (BigDecimal) v;
        return new BigDecimal(String.valueOf(v));
    }

    private LocalDateTime toDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime) return (LocalDateTime) v;
        if (v instanceof java.sql.Timestamp) return ((java.sql.Timestamp) v).toLocalDateTime();
        String s = String.valueOf(v).replace('T', ' ');
        if (s.length() == 10) s = s + " 00:00:00";
        return LocalDateTime.parse(s.replace(' ', 'T'));
    }

    private LocalDate parseDate(String date) {
        if (date == null || date.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(date.trim());
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "日期格式应为 yyyy-MM-dd");
        }
    }
}