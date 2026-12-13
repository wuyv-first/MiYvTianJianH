package com.miyvtianjianh.service;

import dev.langchain4j.data.message.ChatMessage;

import java.util.List;
import java.util.function.Consumer;

public interface AiChatService {

    void streamChat(List<ChatMessage> history, String userText,
                    Consumer<String> onDelta,
                    Consumer<String> onComplete,
                    Consumer<Throwable> onError);

    void streamChat(Long userId, Long sessionId,
                    List<ChatMessage> history, String userText,
                    Consumer<String> onDelta,
                    Consumer<String> onComplete,
                    Consumer<Throwable> onError);
}