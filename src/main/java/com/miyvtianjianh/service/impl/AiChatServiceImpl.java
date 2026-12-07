package com.miyvtianjianh.service.impl;

import com.miyvtianjianh.service.AiChatService;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final StreamingChatModel streamingChatModel;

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