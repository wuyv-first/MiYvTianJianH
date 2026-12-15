package com.miyvtianjianh.common;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    SUCCESS(200, "成功", HttpStatus.OK),

    PARAM_INVALID(40001, "参数校验失败", HttpStatus.BAD_REQUEST),
    SMS_CODE_INVALID(40002, "验证码错误或已过期", HttpStatus.BAD_REQUEST),
    SMS_CODE_FREQUENT(40003, "验证码发送过于频繁", HttpStatus.TOO_MANY_REQUESTS),
    WECHAT_TICKET_INVALID(40004, "微信凭证无效", HttpStatus.BAD_REQUEST),
    CHANNEL_SIGN_INVALID(40005, "渠道验签失败", HttpStatus.BAD_REQUEST),

    UNAUTHORIZED(40101, "未登录或令牌失效", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID(40102, "刷新令牌失效", HttpStatus.UNAUTHORIZED),

    TERMINAL_FORBIDDEN(40301, "当前终端不允许该操作", HttpStatus.FORBIDDEN),
    ROLE_FORBIDDEN(40302, "角色权限不足", HttpStatus.FORBIDDEN),
    DATA_OWNERSHIP_FAIL(40303, "数据归属校验失败", HttpStatus.FORBIDDEN),

    NOT_FOUND(40401, "资源不存在", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND(40402, "用户不存在", HttpStatus.NOT_FOUND),
    CHAT_SESSION_NOT_FOUND(40403, "会话不存在", HttpStatus.NOT_FOUND),
    ADDRESS_NOT_FOUND(40404, "地址不存在", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND(40405, "商品不存在", HttpStatus.NOT_FOUND),
    COUPON_NOT_FOUND(40406, "优惠券不存在", HttpStatus.NOT_FOUND),

    USER_DISABLED(40009, "账号已被禁用", HttpStatus.FORBIDDEN),

    IDEMPOTENCY_HIT(40901, "重复提交", HttpStatus.CONFLICT),
    STATUS_CONFLICT(40902, "状态已变化", HttpStatus.CONFLICT),
    REFUND_AMOUNT_EXCEED(40903, "超出可退额度", HttpStatus.CONFLICT),
    ALREADY_COMMENTED(40904, "该明细已评价", HttpStatus.CONFLICT),
    ORDER_NOT_PAYABLE(40905, "订单不可支付", HttpStatus.CONFLICT),
    DRAINAGE_EXPIRED(40906, "口令已使用或过期", HttpStatus.GONE),
    COUPON_SOLD_OUT(40907, "优惠券已领完或已下架", HttpStatus.CONFLICT),
    COUPON_UNAVAILABLE(40908, "优惠券不可用", HttpStatus.CONFLICT),
    COUPON_ALREADY_CLAIMED(40909, "重复领取", HttpStatus.CONFLICT),

    STOCK_NOT_ENOUGH(40910, "商品库存不足", HttpStatus.CONFLICT),
    ORDER_NOT_FOUND(40911, "订单不存在", HttpStatus.NOT_FOUND),
    ORDER_STATUS_INVALID(40912, "订单状态不允许该操作", HttpStatus.CONFLICT),
    VERSION_CONFLICT(40913, "数据版本冲突", HttpStatus.CONFLICT),
    NO_PERMISSION(40914, "无操作权限", HttpStatus.FORBIDDEN),
    PARAM_ERROR(40915, "参数错误", HttpStatus.BAD_REQUEST),

    CONTENT_UNSAFE(42201, "内容未通过安全审核", HttpStatus.UNPROCESSABLE_ENTITY),
    RATE_LIMIT(42901, "请求过于频繁", HttpStatus.TOO_MANY_REQUESTS),

    SERVER_ERROR(50001, "服务繁忙", HttpStatus.INTERNAL_SERVER_ERROR),
    AI_DEGRADED(50301, "AI能力降级中", HttpStatus.SERVICE_UNAVAILABLE);

    public final int code;
    public final String message;
    public final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public static HttpStatus resolveHttpStatus(int code) {
        for (ErrorCode ec : values()) {
            if (ec.code == code) return ec.httpStatus;
        }
        return HttpStatus.BAD_REQUEST;
    }
}