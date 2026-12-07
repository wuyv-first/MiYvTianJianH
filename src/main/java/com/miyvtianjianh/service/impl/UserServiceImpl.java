package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.dto.req.UpdateUserReq;
import com.miyvtianjianh.dto.resp.UserResp;
import com.miyvtianjianh.dto.resp.UserStatsResp;
import com.miyvtianjianh.entity.User;
import com.miyvtianjianh.mapper.CommentMapper;
import com.miyvtianjianh.mapper.CouponMapper;
import com.miyvtianjianh.mapper.OrderItemMapper;
import com.miyvtianjianh.mapper.OrderMapper;
import com.miyvtianjianh.mapper.UserMapper;
import com.miyvtianjianh.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CommentMapper commentMapper;
    private final CouponMapper couponMapper;

    @Override
    public UserResp getCurrent(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        return toResp(user);
    }

    @Override
    public UserResp updateCurrent(Long userId, UpdateUserReq req) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (req.getNickname() != null) user.setNickname(req.getNickname());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        if (req.getSweetPref() != null) user.setSweetPref(req.getSweetPref());
        if (req.getIcePref() != null) user.setIcePref(req.getIcePref());
        if (req.getSaveChat() != null) user.setSaveChat(req.getSaveChat());
        userMapper.update(user);
        return toResp(user);
    }

    @Override
    public UserStatsResp getStats(Long userId) {
        UserStatsResp resp = new UserStatsResp();
        resp.setCups(orderItemMapper.sumPaidCups(userId));
        resp.setComments(commentMapper.countByUser(userId));
        resp.setCoupons(couponMapper.listMine(userId, LocalDateTime.now()).size());
        resp.setPendingComments(orderItemMapper.countPendingComment(userId));
        resp.setOrders(orderMapper.countByUser(userId, null));
        return resp;
    }

    private UserResp toResp(User user) {
        UserResp resp = new UserResp();
        resp.setId(user.getId());
        resp.setNickname(user.getNickname());
        resp.setAvatar(user.getAvatar());
        resp.setPhoneMask(user.getPhoneMask());
        resp.setSweetPref(user.getSweetPref());
        resp.setIcePref(user.getIcePref());
        resp.setSaveChat(user.getSaveChat());
        return resp;
    }
}