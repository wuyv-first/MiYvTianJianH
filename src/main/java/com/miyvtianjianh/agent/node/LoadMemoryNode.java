package com.miyvtianjianh.agent.node;

import com.miyvtianjianh.agent.MiyuGraphState;
import com.miyvtianjianh.entity.UserMemory;
import com.miyvtianjianh.service.UserMemoryService;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Component
public class LoadMemoryNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "load_memory";

    private final UserMemoryService userMemoryService;
    private final Executor agentExecutor;

    public LoadMemoryNode(UserMemoryService userMemoryService,
                          @Qualifier("agentExecutor") Executor agentExecutor) {
        this.userMemoryService = userMemoryService;
        this.agentExecutor = agentExecutor;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {
        Long userId = state.userId();
        List<UserMemory> memories = userMemoryService.loadActive(userId);
        String context = userMemoryService.buildMemoryContext(memories);

        if (!memories.isEmpty()) {
            List<Long> ids = memories.stream().map(UserMemory::getId).toList();
            agentExecutor.execute(() -> userMemoryService.touchHit(ids));
        }

        Map<String, Object> update = new HashMap<>();
        update.put(MiyuGraphState.KEY_MEMORY_CONTEXT, context);
        return CompletableFuture.completedFuture(update);
    }
}