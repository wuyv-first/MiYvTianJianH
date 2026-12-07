package com.miyvtianjianh.common;

public enum ErrorCode {

    SUCCESS(200, "成功"),

    PARAM_INVALID(40001, "参数校验失败"),
    SMS_CODE_INVALID(40002, "验证码错误或已过期"),
    SMS_CODE_FREQUENT(40003, "验证码发送过于频繁"),
    WECHAT_TICKET_INVALID(40004, "微信凭证无效"),
    CHANNEL_SIGN_INVALID(40005, "渠道验签失败"),

    UNAUTHORIZED(40101, "未登录或令牌失效"),
    REFRESH_TOKEN_INVALID(40102, "刷新令牌失效"),

    TERMINAL_FORBIDDEN(40301, "当前终端不允许该操作"),
    ROLE_FORBIDDEN(40302, "角色权限不足"),
    DATA_OWNERSHIP_FAIL(40303, "数据归属校验失败"),

    NOT_FOUND(40401, "资源不存在"),
    USER_NOT_FOUND(40402, "用户不存在"),
    CHAT_SESSION_NOT_FOUND(40403, "会话不存在"),
    ADDRESS_NOT_FOUND(40404, "地址不存在"),
    PRODUCT_NOT_FOUND(40405, "商品不存在"),
    COUPON_NOT_FOUND(40406, "优惠券不存在"),

    USER_DISABLED(40009, "账号已被禁用"),

    IDEMPOTENCY_HIT(40901, "重复提交"),
    STATUS_CONFLICT(40902, "状态已变化"),
    REFUND_AMOUNT_EXCEED(40903, "超出可退额度"),
    ALREADY_COMMENTED(40904, "该明细已评价"),
    ORDER_NOT_PAYABLE(40905, "订单不可支付"),
    DRAINAGE_EXPIRED(40906, "口令已使用或过期"),
    COUPON_SOLD_OUT(40907, "优惠券已领完或已下架"),
    COUPON_UNAVAILABLE(40908, "优惠券不可用"),
    COUPON_ALREADY_CLAIMED(40909, "重复领取"),

    STOCK_NOT_ENOUGH(40910, "商品库存不足"),
    ORDER_NOT_FOUND(40911, "订单不存在"),
    ORDER_STATUS_INVALID(40912, "订单状态不允许该操作"),
    VERSION_CONFLICT(40913, "数据版本冲突"),
    NO_PERMISSION(40914, "无操作权限"),
    PARAM_ERROR(40915, "参数错误"),

    CONTENT_UNSAFE(42201, "内容未通过安全审核"),
    RATE_LIMIT(42901, "请求过于频繁"),

    SERVER_ERROR(50001, "服务繁忙"),
    AI_DEGRADED(50301, "AI能力降级中");

    public final int code;
    public final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}