package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.common.IdGenerator;
import com.miyvtianjianh.entity.UserMemory;
import com.miyvtianjianh.mapper.UserMemoryMapper;
import com.miyvtianjianh.service.UserMemoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserMemoryServiceImpl implements UserMemoryService {

    private final UserMemoryMapper userMemoryMapper;
    private final IdGenerator idGenerator;

    @Value("${ai.memory.min-confidence:0.70}")
    private double minConfidence;

    @Value("${ai.memory.inject-limit:8}")
    private int injectLimit;

    @Override
    public List<UserMemory> loadActive(Long userId) {
        if (userId == null || userId <= 0L) return List.of();
        return userMemoryMapper.selectActiveByUser(userId, BigDecimal.valueOf(minConfidence), injectLimit);
    }

    @Override
    public void touchHit(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        try {
            userMemoryMapper.batchHit(ids);
        } catch (Exception e) {
            log.warn("记忆命中计数更新失败 ids={}", ids, e);
        }
    }

    @Override
    public void upsertFact(Long userId, Long sessionId, String memoryKey,
                           String memoryValue, String memoryType, double confidence) {
        if (userId == null || userId <= 0L) return;
        if (memoryKey == null || memoryKey.isBlank()) return;
        if (memoryValue == null || memoryValue.isBlank()) return;

        UserMemory m = new UserMemory();
        m.setId(idGenerator.nextId());
        m.setUserId(userId);
        m.setMemoryKey(truncate(memoryKey, 64));
        m.setMemoryValue(truncate(memoryValue, 500));
        m.setMemoryType(normalizeType(memoryType));
        m.setConfidence(BigDecimal.valueOf(Math.max(0.0, Math.min(1.0, confidence))));
        m.setSourceSessionId(sessionId == null || sessionId <= 0L ? null : sessionId);
        userMemoryMapper.upsert(m);
    }

    @Override
    public String buildMemoryContext(List<UserMemory> memories) {
        if (memories == null || memories.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("【用户已知偏好】\n");
        for (UserMemory m : memories) {
            sb.append("- ").append(m.getMemoryKey()).append(": ").append(m.getMemoryValue()).append('\n');
        }
        return sb.toString().trim();
    }

    private static String normalizeType(String type) {
        if (type == null) return "PREF";
        String t = type.trim().toUpperCase();
        return ("PREF".equals(t) || "FACT".equals(t) || "EVENT".equals(t)) ? t : "PREF";
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}