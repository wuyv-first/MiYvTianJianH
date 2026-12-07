package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.req.ApplyRefundReq;
import com.miyvtianjianh.dto.resp.RefundResp;

public interface RefundService {

    RefundResp apply(Long userId, ApplyRefundReq req);

    RefundResp getDetail(Long userId, Long refundId);
}