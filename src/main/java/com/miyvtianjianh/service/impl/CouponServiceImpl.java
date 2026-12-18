package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.resp.CouponResp;
import com.miyvtianjianh.entity.Coupon;
import com.miyvtianjianh.entity.UserCoupon;
import com.miyvtianjianh.mapper.CouponMapper;
import com.miyvtianjianh.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final IdGenerator idGenerator;

    @Override
    public List<CouponResp> listAvailable() {
        List<Coupon> list = couponMapper.listAvailable(LocalDateTime.now());
        return list.stream().map(this::toResp).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void claim(Long userId, Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) throw new BusinessException(ErrorCode.COUPON_NOT_FOUND);

        UserCoupon existing = couponMapper.selectByUserAndCoupon(userId, couponId);
        if (existing != null) throw new BusinessException(ErrorCode.COUPON_ALREADY_CLAIMED);

        int issued = couponMapper.incrementIssuedCount(couponId);
        if (issued == 0) throw new BusinessException(ErrorCode.COUPON_SOLD_OUT);

        UserCoupon uc = new UserCoupon();
        uc.setId(idGenerator.nextId());
        uc.setCouponId(couponId);
        uc.setUserId(userId);
        uc.setStatus(0);
        uc.setVersion(0);
        uc.setReceivedTime(LocalDateTime.now());
        uc.setExpireTime(coupon.getValidTo());
        couponMapper.insertUserCoupon(uc);
    }

    @Override
    public List<CouponResp> listMine(Long userId) {
        List<UserCoupon> mine = couponMapper.listMine(userId, LocalDateTime.now());
        return mine.stream()
                .map(uc -> {
                    Coupon coupon = couponMapper.selectAdminById(uc.getCouponId());
                    if (coupon == null) return null;
                    CouponResp r = new CouponResp();
                    r.setId(uc.getCouponId());
                    r.setName(coupon.getName());
                    r.setThresholdAmount(coupon.getThresholdAmount());
                    r.setReduceAmount(coupon.getReduceAmount());
                    r.setValidFrom(uc.getReceivedTime());
                    r.setValidTo(uc.getExpireTime());
                    return r;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<CouponResp> listExpired(Long userId) {
        List<UserCoupon> expired = couponMapper.listExpired(userId, LocalDateTime.now());
        return expired.stream()
                .map(uc -> {
                    Coupon coupon = couponMapper.selectAdminById(uc.getCouponId());
                    if (coupon == null) return null;
                    CouponResp r = new CouponResp();
                    r.setId(uc.getCouponId());
                    r.setName(coupon.getName());
                    r.setThresholdAmount(coupon.getThresholdAmount());
                    r.setReduceAmount(coupon.getReduceAmount());
                    r.setValidFrom(uc.getReceivedTime());
                    r.setValidTo(uc.getExpireTime());
                    return r;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private CouponResp toResp(Coupon c) {
        CouponResp r = new CouponResp();
        r.setId(c.getId());
        r.setName(c.getName());
        r.setThresholdAmount(c.getThresholdAmount());
        r.setReduceAmount(c.getReduceAmount());
        r.setValidFrom(c.getValidFrom());
        r.setValidTo(c.getValidTo());
        return r;
    }
}