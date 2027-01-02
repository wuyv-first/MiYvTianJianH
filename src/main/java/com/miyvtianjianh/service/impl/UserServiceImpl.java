package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.dto.req.UpdateUserReq;
import com.miyvtianjianh.dto.resp.ConsumptionSummaryResp;
import com.miyvtianjianh.dto.resp.DailyConsumptionResp;
import com.miyvtianjianh.dto.resp.DailyItemRow;
import com.miyvtianjianh.dto.resp.ProductConsumptionResp;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    @Override
    public ConsumptionSummaryResp getConsumptionSummary(Long userId) {
        ConsumptionSummaryResp resp = new ConsumptionSummaryResp();
        BigDecimal totalSpend = orderItemMapper.sumPaidAmount(userId);
        resp.setTotalSpend(totalSpend == null ? BigDecimal.ZERO : totalSpend);
        resp.setTotalOrders(orderItemMapper.countConsumptionOrders(userId));

        List<ProductConsumptionResp> products = orderItemMapper.listProductConsumption(userId);
        long cups = 0;
        if (products != null) {
            for (ProductConsumptionResp p : products) {
                cups += p.getTotalQuantity();
            }
        }
        resp.setTotalCups(cups);
        resp.setTotalProducts(products == null ? 0 : products.size());
        return resp;
    }

    @Override
    public List<ProductConsumptionResp> listProductConsumption(Long userId) {
        List<ProductConsumptionResp> rows = orderItemMapper.listProductConsumption(userId);
        return rows == null ? new ArrayList<>() : rows;
    }

    @Override
    public List<DailyConsumptionResp> listDailyConsumption(Long userId) {
        List<DailyItemRow> rows = orderItemMapper.listDailyItems(userId);
        if (rows == null || rows.isEmpty()) return new ArrayList<>();

        Map<String, DailyConsumptionResp> grouped = new LinkedHashMap<>();
        for (DailyItemRow row : rows) {
            DailyConsumptionResp day = grouped.computeIfAbsent(row.getDate(), d -> {
                DailyConsumptionResp resp = new DailyConsumptionResp();
                resp.setDate(d);
                resp.setTotalAmount(BigDecimal.ZERO);
                resp.setTotalQuantity(0);
                resp.setItems(new ArrayList<>());
                return resp;
            });

            DailyConsumptionResp.DailyItem item = new DailyConsumptionResp.DailyItem();
            item.setProductId(row.getProductId());
            item.setProductName(row.getProductName());
            item.setProductImage(row.getProductImage());
            item.setQuantity(row.getQuantity());
            item.setAmount(row.getAmount() == null ? BigDecimal.ZERO : row.getAmount());
            day.getItems().add(item);

            BigDecimal amount = row.getAmount() == null ? BigDecimal.ZERO : row.getAmount();
            day.setTotalAmount(day.getTotalAmount().add(amount));
            day.setTotalQuantity(day.getTotalQuantity() + row.getQuantity());
        }
        return new ArrayList<>(grouped.values());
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