package com.miyvtianjianh.agent.node;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.miyvtianjianh.agent.MiyuGraphState;
import com.miyvtianjianh.service.UserMemoryService;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Component
public class MemoryWriterNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "memory_writer";

    private static final String EXTRACT_PROMPT = """
            你是用户偏好抽取器。根据这轮对话，抽取值得长期记住的稳定事实。
            只抽取：口味偏好、忌口、过敏、常点商品、称呼偏好、场景偏好。
            不要抽取：一次性情绪、闲聊内容、对本轮问题的临时描述。
            key 必须严格从以下固定词表中选取，禁止自创：
            sweet_pref（甜度偏好）
            ice_pref（冰量偏好）
            dietary_restriction（忌口/过敏/健康限制，如血糖高、乳糖不耐）
            favorite_product（常点或明确喜欢的商品）
            favorite_category（偏好的品类）
            dislike（明确讨厌或不吃的东西）
            nickname_pref（希望被如何称呼）
            scene_pref（常用场景，如加班后、下午茶）
            输出 JSON 数组，每个元素形如：
            {"key":"dietary_restriction","value":"血糖偏高，不宜吃太甜","type":"FACT","confidence":0.9}
            value 为中文自然语言（不超过 500 字符），type 只能是 PREF / FACT / EVENT 之一，
            confidence 为 0 到 1 之间的小数。
            没有可抽取内容时输出空数组 []。不要输出 JSON 以外的任何文字。
            """;

    private static final java.util.Set<String> ALLOWED_KEYS = java.util.Set.of(
            "sweet_pref", "ice_pref", "dietary_restriction", "favorite_product",
            "favorite_category", "dislike", "nickname_pref", "scene_pref"
    );

    private final ChatModel chatModel;
    private final UserMemoryService userMemoryService;
    private final ObjectMapper objectMapper;
    private final Executor agentExecutor;

    @Value("${ai.memory.write-min-confidence:0.60}")
    private double writeMinConfidence;

    public MemoryWriterNode(ChatModel chatModel,
                            UserMemoryService userMemoryService,
                            ObjectMapper objectMapper,
                            @Qualifier("agentExecutor") Executor agentExecutor) {
        this.chatModel = chatModel;
        this.userMemoryService = userMemoryService;
        this.objectMapper = objectMapper;
        this.agentExecutor = agentExecutor;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {
        Long userId = state.userId();
        Long sessionId = state.sessionId();
        String userInput = state.userInput();
        String finalText = state.finalText();

        if (userId == null || userId <= 0L || finalText == null || finalText.isBlank()) {
            return CompletableFuture.completedFuture(Map.of());
        }

        agentExecutor.execute(() -> extractAndSave(userId, sessionId, userInput, finalText));
        return CompletableFuture.completedFuture(Map.of());
    }

    private void extractAndSave(Long userId, Long sessionId, String userInput, String finalText) {
        try {
            String json = chatModel.chat(List.of(
                    SystemMessage.from(EXTRACT_PROMPT),
                    UserMessage.from("用户：" + userInput + "\n店员：" + finalText)
            )).aiMessage().text();

            List<Map<String, Object>> facts = objectMapper.readValue(
                    stripJsonFence(json), new TypeReference<List<Map<String, Object>>>() {});

            for (Map<String, Object> fact : facts) {
                String key = String.valueOf(fact.getOrDefault("key", ""));
                String value = String.valueOf(fact.getOrDefault("value", ""));
                String type = String.valueOf(fact.getOrDefault("type", "PREF"));
                double confidence = toDouble(fact.get("confidence"), 0.0);

                if (key.isBlank() || value.isBlank() || confidence < writeMinConfidence) continue;
                if (!ALLOWED_KEYS.contains(key)) {
                    log.debug("忽略词表外的记忆键 key={}", key);
                    continue;
                }
                userMemoryService.upsertFact(userId, sessionId, key, value, type, confidence);
            }
        } catch (Exception e) {
            log.warn("记忆抽取失败，忽略本次写入 userId={}", userId, e);
        }
    }

    private static double toDouble(Object raw, double fallback) {
        if (raw instanceof Number n) return n.doubleValue();
        if (raw == null) return fallback;
        try {
            return Double.parseDouble(String.valueOf(raw));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String stripJsonFence(String raw) {
        if (raw == null) return "[]";
        String s = raw.trim();
        if (s.startsWith("```")) {
            int start = s.indexOf('\n');
            if (start > 0) s = s.substring(start + 1);
            int end = s.lastIndexOf("```");
            if (end > 0) s = s.substring(0, end);
        }
        s = s.trim();
        int arrayStart = s.indexOf('[');
        int arrayEnd = s.lastIndexOf(']');
        if (arrayStart >= 0 && arrayEnd > arrayStart) {
            s = s.substring(arrayStart, arrayEnd + 1);
        }
        return s.isBlank() ? "[]" : s;
    }
}