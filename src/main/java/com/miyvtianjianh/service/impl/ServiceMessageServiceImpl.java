package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.BusinessException;
import com.miyvtianjianh.common.ErrorCode;
import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.dto.resp.AdminConversationResp;
import com.miyvtianjianh.dto.resp.ServiceMessageResp;
import com.miyvtianjianh.entity.ServiceMessage;
import com.miyvtianjianh.entity.Shop;
import com.miyvtianjianh.entity.User;
import com.miyvtianjianh.mapper.ServiceMessageMapper;
import com.miyvtianjianh.mapper.ShopMapper;
import com.miyvtianjianh.mapper.UserMapper;
import com.miyvtianjianh.service.ServiceMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceMessageServiceImpl implements ServiceMessageService {

    private final ServiceMessageMapper messageMapper;
    private final ShopMapper shopMapper;
    private final UserMapper userMapper;
    private final IdGenerator idGenerator;

    private Long defaultShopId() {
        Shop shop = shopMapper.selectDefaultShop();
        if (shop == null) throw new BusinessException(ErrorCode.NOT_FOUND, "门店不存在");
        return shop.getId();
    }

    @Override
    public List<ServiceMessageResp> listForUser(Long userId) {
        Long shopId = defaultShopId();
        return messageMapper.listByUser(userId, shopId).stream().map(this::toResp).toList();
    }

    @Override
    public List<ServiceMessageResp> listForShop(Long shopId) {
        return messageMapper.listByShop(shopId).stream().map(this::toResp).toList();
    }

    @Override
    public List<AdminConversationResp> listConversations(Long shopId) {
        List<java.util.Map<String, Object>> rows = messageMapper.listConversations(shopId);
        List<AdminConversationResp> list = new java.util.ArrayList<>();
        for (java.util.Map<String, Object> row : rows) {
            Long userId = toLong(row.get("user_id"));
            AdminConversationResp r = new AdminConversationResp();
            r.setUserId(userId);
            r.setMessageCount(toLong(row.get("message_count")));
            r.setUnreadCount(toLong(row.get("unread_count")));
            r.setLastContent(row.get("last_content") == null ? null : String.valueOf(row.get("last_content")));
            r.setLastRole(row.get("last_role") == null ? null : String.valueOf(row.get("last_role")));
            r.setLastTime(toDateTime(row.get("last_time")));
            User u = userId == null ? null : userMapper.selectById(userId);
            if (u != null) {
                r.setNickname(u.getNickname());
                r.setAvatar(u.getAvatar());
                r.setPhoneMask(u.getPhoneMask());
            } else {
                r.setNickname("顾客");
            }
            list.add(r);
        }
        return list;
    }

    @Override
    public List<ServiceMessageResp> listForShopUser(Long shopId, Long userId) {
        return messageMapper.listByUserInShop(userId, shopId).stream().map(this::toResp).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markHandledForUser(Long shopId, Long userId) {
        messageMapper.markHandledByUserInShop(userId, shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceMessageResp sendByUser(Long userId, String content) {
        ServiceMessage m = new ServiceMessage();
        m.setId(idGenerator.nextId());
        m.setUserId(userId);
        m.setShopId(defaultShopId());
        m.setRole("user");
        m.setContent(content);
        m.setHandled(0);
        m.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(m);
        return toResp(m);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ServiceMessageResp replyByAdmin(Long shopId, Long userId, String content) {
        ServiceMessage m = new ServiceMessage();
        m.setId(idGenerator.nextId());
        m.setUserId(userId);
        m.setShopId(shopId);
        m.setRole("admin");
        m.setContent(content);
        m.setHandled(1);
        m.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(m);
        messageMapper.markHandledByUser(userId, shopId);
        return toResp(m);
    }

    @Override
    public int countUnhandled(Long shopId) {
        return messageMapper.countUnhandled(shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markHandled(Long shopId) {
        messageMapper.markHandled(shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markHandledByUser(Long userId) {
        messageMapper.markHandledByUser(userId, defaultShopId());
    }

    private Long toLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        return Long.parseLong(String.valueOf(v));
    }

    private LocalDateTime toDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime) return (LocalDateTime) v;
        if (v instanceof java.sql.Timestamp) return ((java.sql.Timestamp) v).toLocalDateTime();
        String s = String.valueOf(v).replace('T', ' ');
        if (s.length() == 10) s = s + " 00:00:00";
        return LocalDateTime.parse(s.replace(' ', 'T'));
    }

    private ServiceMessageResp toResp(ServiceMessage m) {
        ServiceMessageResp r = new ServiceMessageResp();
        r.setId(m.getId());
        r.setUserId(m.getUserId());
        r.setRole(m.getRole());
        r.setContent(m.getContent());
        r.setHandled(m.getHandled());
        r.setCreatedTime(m.getCreatedTime());
        return r;
    }
}