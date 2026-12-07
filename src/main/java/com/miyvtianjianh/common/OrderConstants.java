package com.miyvtianjianh.common;

public final class OrderConstants {

    private OrderConstants() {}

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_DELIVERING = "DELIVERING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String PAY_CHANNEL_WECHAT = "WECHAT";
    public static final String PAY_CHANNEL_ALIPAY = "ALIPAY";

    public static final String PAY_STATUS_INIT = "INIT";
    public static final String PAY_STATUS_SUCCESS = "SUCCESS";
    public static final String PAY_STATUS_FAILED = "FAILED";
    public static final String PAY_STATUS_REFUNDING = "REFUNDING";
    public static final String PAY_STATUS_REFUNDED = "REFUNDED";

    public static final String REFUND_APPLYING = "APPLYING";
    public static final String REFUND_APPROVED = "APPROVED";
    public static final String REFUND_REJECTED = "REJECTED";
    public static final String REFUND_SUCCESS = "SUCCESS";

    public static final String REFUND_TYPE_GOODS = "GOODS";
    public static final String REFUND_TYPE_SERVICE = "SERVICE";

    public static final int ITEM_REFUND_NONE = 0;
    public static final int ITEM_REFUND_APPLYING = 1;
    public static final int ITEM_REFUND_APPROVED = 2;

    public static final int DELIVERY_TYPE_TAKEAWAY = 1;
    public static final int DELIVERY_TYPE_DELIVERY = 2;
}