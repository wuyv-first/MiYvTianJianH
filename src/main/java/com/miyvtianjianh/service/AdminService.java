package com.miyvtianjianh.service;

import com.miyvtianjianh.common.PageResult;
import com.miyvtianjianh.dto.req.AdminOrderQueryReq;
import com.miyvtianjianh.dto.req.MerchantLoginReq;
import com.miyvtianjianh.dto.resp.AdminDashboardResp;
import com.miyvtianjianh.dto.resp.AdminProfileResp;
import com.miyvtianjianh.dto.resp.MerchantLoginResp;
import com.miyvtianjianh.dto.resp.OrderDetailResp;
import com.miyvtianjianh.dto.resp.OrderListItemResp;

public interface AdminService {

    MerchantLoginResp login(MerchantLoginReq req);

    AdminProfileResp getProfile(Long userId);

    AdminProfileResp updateProfile(Long userId, String realName);

    void updatePassword(Long userId, String oldPassword, String newPassword);

    void logout(String token);

    AdminDashboardResp dashboard(Long shopId);

    PageResult<OrderListItemResp> listOrders(Long shopId, AdminOrderQueryReq req);

    OrderDetailResp getOrderDetail(Long shopId, Long orderId);

    OrderDetailResp shipOrder(Long shopId, Long orderId);

    OrderDetailResp completeOrder(Long shopId, Long orderId);

    PageResult<com.miyvtianjianh.dto.resp.RefundResp> listRefunds(Long shopId, String status, int pageNum, int pageSize);

    com.miyvtianjianh.dto.resp.RefundResp auditRefund(Long shopId, Long refundId, boolean approve, String rejectReason);

    PageResult<com.miyvtianjianh.dto.resp.AdminCommentResp> listComments(Long shopId, com.miyvtianjianh.dto.req.AdminCommentQueryReq req);

    long countPendingComments(Long shopId);

    com.miyvtianjianh.dto.resp.AdminCommentResp auditComment(Long shopId, Long commentId, boolean approve);

    com.miyvtianjianh.dto.resp.AdminCommentResp replyComment(Long shopId, Long commentId, String reply);

    com.miyvtianjianh.dto.resp.AdminCommentResp toggleTopComment(Long shopId, Long commentId, boolean top);

    PageResult<com.miyvtianjianh.dto.resp.AdminProductResp> listProducts(Long shopId,
                                                                        com.miyvtianjianh.dto.req.AdminProductQueryReq req);

    com.miyvtianjianh.dto.resp.AdminProductResp updateProductStock(Long shopId, Long productId, int stock);

    com.miyvtianjianh.dto.resp.AdminProductResp createProduct(Long shopId,
                                                              com.miyvtianjianh.dto.req.AdminProductSaveReq req);

    com.miyvtianjianh.dto.resp.AdminProductResp updateProduct(Long shopId, Long productId,
                                                              com.miyvtianjianh.dto.req.AdminProductSaveReq req);

    com.miyvtianjianh.dto.resp.AdminProductResp toggleProductStatus(Long shopId, Long productId, boolean online);

    void deleteProduct(Long shopId, Long productId);

    PageResult<com.miyvtianjianh.dto.resp.AdminCouponResp> listCoupons(Long shopId, int pageNum, int pageSize);

    com.miyvtianjianh.dto.resp.AdminCouponResp createCoupon(Long shopId, com.miyvtianjianh.dto.req.AdminCouponSaveReq req);

    com.miyvtianjianh.dto.resp.AdminCouponResp updateCoupon(Long shopId, Long couponId, com.miyvtianjianh.dto.req.AdminCouponSaveReq req);

    com.miyvtianjianh.dto.resp.AdminCouponResp toggleCouponStatus(Long shopId, Long couponId, boolean online);

    void deleteCoupon(Long shopId, Long couponId);

    PageResult<com.miyvtianjianh.dto.resp.AdminCustomerResp> listCustomers(Long shopId, int pageNum, int pageSize);

    com.miyvtianjianh.dto.resp.AdminStatsResp stats(Long shopId, int days);
}