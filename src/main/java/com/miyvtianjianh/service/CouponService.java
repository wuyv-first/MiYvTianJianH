package com.miyvtianjianh.service;

import com.miyvtianjianh.dto.resp.CouponResp;

import java.util.List;

public interface CouponService {

    List<CouponResp> listAvailable();

    void claim(Long userId, Long couponId);

    List<CouponResp> listMine(Long userId);

    List<CouponResp> listExpired(Long userId);
}