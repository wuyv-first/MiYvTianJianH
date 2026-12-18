package com.miyvtianjianh.controller;

import com.miyvtianjianh.common.ApiResponse;
import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.AdminCommentQueryReq;
import com.miyvtianjianh.dto.req.AdminCouponSaveReq;
import com.miyvtianjianh.dto.req.AdminOrderQueryReq;
import com.miyvtianjianh.dto.req.AdminPasswordUpdateReq;
import com.miyvtianjianh.dto.req.AdminProductQueryReq;
import com.miyvtianjianh.dto.req.AdminProductSaveReq;
import com.miyvtianjianh.dto.req.AdminProfileUpdateReq;
import com.miyvtianjianh.dto.req.CommentReplyReq;
import com.miyvtianjianh.dto.req.MerchantLoginReq;
import com.miyvtianjianh.dto.req.ServiceMessageSendReq;
import com.miyvtianjianh.dto.resp.AdminCommentResp;
import com.miyvtianjianh.dto.resp.AdminCouponResp;
import com.miyvtianjianh.dto.resp.AdminConversationResp;
import com.miyvtianjianh.dto.resp.AdminCustomerResp;
import com.miyvtianjianh.dto.resp.AdminDashboardResp;
import com.miyvtianjianh.dto.resp.AdminProductResp;
import com.miyvtianjianh.dto.resp.AdminProfileResp;
import com.miyvtianjianh.dto.resp.AdminStatsResp;
import com.miyvtianjianh.dto.resp.MerchantLoginResp;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;
import com.miyvtianjianh.dto.resp.RefundResp;
import com.miyvtianjianh.dto.resp.ServiceMessageResp;
import com.miyvtianjianh.security.UserContext;
import com.miyvtianjianh.service.AdminService;
import com.miyvtianjianh.service.ServiceMessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final ServiceMessageService serviceMessageService;

    @PostMapping("/auth/login")
    public ApiResponse<MerchantLoginResp> login(@Valid @RequestBody MerchantLoginReq req) {
        return ApiResponse.ok(adminService.login(req));
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String header) {
        String token = header != null && header.startsWith("Bearer ") ? header.substring(7) : null;
        adminService.logout(token);
        return ApiResponse.ok(null);
    }

    @GetMapping("/me")
    public ApiResponse<AdminProfileResp> me() {
        return ApiResponse.ok(adminService.getProfile(getUserId()));
    }

    @PutMapping("/me")
    public ApiResponse<AdminProfileResp> updateMe(@Valid @RequestBody AdminProfileUpdateReq req) {
        return ApiResponse.ok(adminService.updateProfile(getUserId(), req.getRealName()));
    }

    @PutMapping("/me/password")
    public ApiResponse<Void> updatePassword(@Valid @RequestBody AdminPasswordUpdateReq req) {
        adminService.updatePassword(getUserId(), req.getOldPassword(), req.getNewPassword());
        return ApiResponse.ok(null);
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardResp> dashboard() {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.dashboard(shopId));
    }

    @GetMapping("/orders")
    public ApiResponse<PageResult<OrderListItemResp>> listOrders(AdminOrderQueryReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listOrders(shopId, req));
    }

    @GetMapping("/orders/{orderId}")
    public ApiResponse<OrderDetailResp> getOrder(@PathVariable Long orderId) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.getOrderDetail(shopId, orderId));
    }

    @PostMapping("/orders/{orderId}/ship")
    public ApiResponse<OrderDetailResp> ship(@PathVariable Long orderId) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.shipOrder(shopId, orderId));
    }

    @PostMapping("/orders/{orderId}/complete")
    public ApiResponse<OrderDetailResp> complete(@PathVariable Long orderId) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.completeOrder(shopId, orderId));
    }

    @GetMapping("/refunds")
    public ApiResponse<PageResult<RefundResp>> listRefunds(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listRefunds(shopId, status, pageNum, pageSize));
    }

    @PostMapping("/refunds/{refundId}/audit")
    public ApiResponse<RefundResp> auditRefund(@PathVariable Long refundId,
                                               @RequestParam boolean approve,
                                               @RequestParam(required = false) String rejectReason) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.auditRefund(shopId, refundId, approve, rejectReason));
    }

    @GetMapping("/comments")
    public ApiResponse<PageResult<AdminCommentResp>> listComments(AdminCommentQueryReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listComments(shopId, req));
    }

    @GetMapping("/comments/pending-count")
    public ApiResponse<Long> pendingCommentCount() {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.countPendingComments(shopId));
    }

    @PostMapping("/comments/{commentId}/audit")
    public ApiResponse<AdminCommentResp> auditComment(@PathVariable Long commentId,
                                                      @RequestParam boolean approve) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.auditComment(shopId, commentId, approve));
    }

    @PostMapping("/comments/{commentId}/reply")
    public ApiResponse<AdminCommentResp> replyComment(@PathVariable Long commentId,
                                                      @RequestBody CommentReplyReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.replyComment(shopId, commentId, req.getReply()));
    }

    @PostMapping("/comments/{commentId}/top")
    public ApiResponse<AdminCommentResp> topComment(@PathVariable Long commentId,
                                                    @RequestParam boolean top) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.toggleTopComment(shopId, commentId, top));
    }

    @GetMapping("/messages")
    public ApiResponse<List<ServiceMessageResp>> listMessages() {
        Long shopId = getShopId();
        return ApiResponse.ok(serviceMessageService.listForShop(shopId));
    }

    @GetMapping("/messages/conversations")
    public ApiResponse<List<AdminConversationResp>> listConversations() {
        Long shopId = getShopId();
        return ApiResponse.ok(serviceMessageService.listConversations(shopId));
    }

    @GetMapping("/messages/user/{userId}")
    public ApiResponse<List<ServiceMessageResp>> listUserMessages(@PathVariable Long userId) {
        Long shopId = getShopId();
        return ApiResponse.ok(serviceMessageService.listForShopUser(shopId, userId));
    }

    @PostMapping("/messages/user/{userId}/read")
    public ApiResponse<Void> markUserMessagesRead(@PathVariable Long userId) {
        Long shopId = getShopId();
        serviceMessageService.markHandledForUser(shopId, userId);
        return ApiResponse.ok();
    }

    @PostMapping("/messages/reply")
    public ApiResponse<ServiceMessageResp> replyMessage(@Valid @RequestBody ServiceMessageSendReq req) {
        Long shopId = getShopId();
        if (req.getUserId() == null) throw new BusinessException(ErrorCode.PARAM_INVALID, "缺少用户ID");
        return ApiResponse.ok(serviceMessageService.replyByAdmin(shopId, req.getUserId(), req.getContent()));
    }

    @GetMapping("/messages/unread")
    public ApiResponse<Integer> unreadMessages() {
        Long shopId = getShopId();
        return ApiResponse.ok(serviceMessageService.countUnhandled(shopId));
    }

    @PostMapping("/messages/read")
    public ApiResponse<Void> markMessagesRead() {
        Long shopId = getShopId();
        serviceMessageService.markHandled(shopId);
        return ApiResponse.ok();
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<AdminProductResp>> listProducts(AdminProductQueryReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listProducts(shopId, req));
    }

    @PostMapping("/products")
    public ApiResponse<AdminProductResp> createProduct(@Valid @RequestBody AdminProductSaveReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.createProduct(shopId, req));
    }

    @PutMapping("/products/{productId}")
    public ApiResponse<AdminProductResp> updateProduct(@PathVariable Long productId,
                                                       @Valid @RequestBody AdminProductSaveReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.updateProduct(shopId, productId, req));
    }

    @PostMapping("/products/{productId}/status")
    public ApiResponse<AdminProductResp> toggleProductStatus(@PathVariable Long productId,
                                                             @RequestParam boolean online) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.toggleProductStatus(shopId, productId, online));
    }

    @DeleteMapping("/products/{productId}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long productId) {
        Long shopId = getShopId();
        adminService.deleteProduct(shopId, productId);
        return ApiResponse.ok();
    }

    @PostMapping("/products/{productId}/stock")
    public ApiResponse<AdminProductResp> updateStock(@PathVariable Long productId,
                                                    @RequestParam int stock) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.updateProductStock(shopId, productId, stock));
    }

    @GetMapping("/coupons")
    public ApiResponse<PageResult<AdminCouponResp>> listCoupons(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listCoupons(shopId, pageNum, pageSize));
    }

    @PostMapping("/coupons")
    public ApiResponse<AdminCouponResp> createCoupon(@RequestBody AdminCouponSaveReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.createCoupon(shopId, req));
    }

    @PutMapping("/coupons/{couponId}")
    public ApiResponse<AdminCouponResp> updateCoupon(@PathVariable Long couponId,
                                                     @RequestBody AdminCouponSaveReq req) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.updateCoupon(shopId, couponId, req));
    }

    @PostMapping("/coupons/{couponId}/status")
    public ApiResponse<AdminCouponResp> toggleCouponStatus(@PathVariable Long couponId,
                                                           @RequestParam boolean online) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.toggleCouponStatus(shopId, couponId, online));
    }
    @DeleteMapping("/coupons/{couponId}")
    public ApiResponse<Void> deleteCoupon(@PathVariable Long couponId) {
        Long shopId = getShopId();
        adminService.deleteCoupon(shopId, couponId);
        return ApiResponse.ok();
    }
    @GetMapping("/customers")
    public ApiResponse<PageResult<AdminCustomerResp>> listCustomers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.listCustomers(shopId, pageNum, pageSize));
    }

    @GetMapping("/stats")
    public ApiResponse<AdminStatsResp> stats(@RequestParam(defaultValue = "7") int days) {
        Long shopId = getShopId();
        return ApiResponse.ok(adminService.stats(shopId, days));
    }

    private Long getShopId() {
        Long shopId = UserContext.getShopId();
        if (shopId == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return shopId;
    }

    private Long getUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) throw new BusinessException(ErrorCode.UNAUTHORIZED);
        return userId;
    }
}