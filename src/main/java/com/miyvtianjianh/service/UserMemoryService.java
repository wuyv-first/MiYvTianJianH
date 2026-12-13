package com.miyvtianjianh.service;

import com.miyvtianjianh.entity.UserMemory;

import java.util.List;

public interface UserMemoryService {

    List<UserMemory> loadActive(Long userId);

    void touchHit(List<Long> ids);

    void upsertFact(Long userId, Long sessionId, String memoryKey,
                    String memoryValue, String memoryType, double confidence);

    String buildMemoryContext(List<UserMemory> memories);
}