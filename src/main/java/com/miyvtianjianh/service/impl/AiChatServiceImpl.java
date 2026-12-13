package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.agent.MiyuAgentGraph;
import com.miyvtianjianh.agent.MiyuGraphState;
import com.miyvtianjianh.service.AiChatService;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.streaming.StreamingOutput;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final StreamingChatModel streamingChatModel;
    private final MiyuAgentGraph miyuAgentGraph;

    @Value("${ai.agent.enabled:true}")
    private boolean agentEnabled;

    private static final String SYSTEM_PROMPT = """
            你是「蜜语甜间」甜品店的治愈系店员小蜜。
            说话温柔、简短，先共情用户的情绪，再自然推荐店里的一款甜品。
            不要编造不存在的商品，不要给医疗或心理诊断建议。
            """;

    @Override
    public void streamChat(List<ChatMessage> history, String userText,
                           Consumer<String> onDelta,
                           Consumer<String> onComplete,
                           Consumer<Throwable> onError) {
        streamChat(0L, 0L, history, userText, onDelta, onComplete, onError);
    }

    @Override
    public void streamChat(Long userId, Long sessionId,
                           List<ChatMessage> history, String userText,
                           Consumer<String> onDelta,
                           Consumer<String> onComplete,
                           Consumer<Throwable> onError) {

        if (!agentEnabled) {
            legacyStreamChat(history, userText, onDelta, onComplete, onError);
            return;
        }

        try {
            Map<String, Object> inputs = new HashMap<>();
            inputs.put(MiyuGraphState.KEY_HISTORY, history == null ? new ArrayList<>() : history);
            inputs.put(MiyuGraphState.KEY_USER_ID, userId == null ? 0L : userId);
            inputs.put(MiyuGraphState.KEY_SESSION_ID, sessionId == null ? 0L : sessionId);
            inputs.put(MiyuGraphState.KEY_USER_INPUT, userText == null ? "" : userText);

            StringBuilder streamed = new StringBuilder();
            String finalText = null;

            for (NodeOutput<MiyuGraphState> output : miyuAgentGraph.stream(inputs, sessionId)) {
                if (output instanceof StreamingOutput<?> streaming) {
                    String chunk = streaming.chunk();
                    if (chunk != null && !chunk.isEmpty()) {
                        streamed.append(chunk);
                        onDelta.accept(chunk);
                    }
                }
                if (output.state() != null) {
                    String candidate = output.state().finalText();
                    if (candidate != null && !candidate.isBlank()) {
                        finalText = candidate;
                    }
                }
            }

            String answer = (finalText != null && !finalText.isBlank())
                    ? finalText : streamed.toString();

            if (answer.isBlank()) {
                legacyStreamChat(history, userText, onDelta, onComplete, onError);
                return;
            }
            onComplete.accept(answer);

        } catch (Exception e) {
            log.error("LangGraph 执行失败，回落到直连模型", e);
            legacyStreamChat(history, userText, onDelta, onComplete, onError);
        }
    }

    private void legacyStreamChat(List<ChatMessage> history, String userText,
                                  Consumer<String> onDelta,
                                  Consumer<String> onComplete,
                                  Consumer<Throwable> onError) {

        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(SYSTEM_PROMPT));
        if (history != null) messages.addAll(history);
        messages.add(UserMessage.from(userText));

        StringBuilder full = new StringBuilder();

        streamingChatModel.chat(messages, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String partialResponse) {
                full.append(partialResponse);
                onDelta.accept(partialResponse);
            }

            @Override
            public void onCompleteResponse(ChatResponse response) {
                onComplete.accept(full.toString());
            }

            @Override
            public void onError(Throwable error) {
                log.error("AI 调用失败", error);
                onError.accept(error);
            }
        });
    }
}