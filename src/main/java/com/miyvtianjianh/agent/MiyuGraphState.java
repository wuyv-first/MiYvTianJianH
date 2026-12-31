package com.miyvtianjianh.agent;

import dev.langchain4j.data.message.ChatMessage;
import org.bsc.langgraph4j.state.AgentState;
import org.bsc.langgraph4j.state.Channel;
import org.bsc.langgraph4j.state.Channels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MiyuGraphState extends AgentState {

    public static final String KEY_HISTORY = "history";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_SESSION_ID = "session_id";
    public static final String KEY_USER_INPUT = "user_input";
    public static final String KEY_MEMORY_CONTEXT = "memory_context";
    public static final String KEY_ROUTE = "route";
    public static final String KEY_COMMENT_ANALYSIS = "comment_analysis";
    public static final String KEY_PRODUCT_CONTEXT = "product_context";
    public static final String KEY_FINAL_TEXT = "final_text";

    public static final String ROUTE_CHAT = "CHAT";
    public static final String ROUTE_COMMENT = "COMMENT";

    public static final Map<String, Channel<?>> SCHEMA = Map.of(
            KEY_HISTORY, Channels.base(ArrayList::new),
            KEY_USER_ID, Channels.base(() -> 0L),
            KEY_SESSION_ID, Channels.base(() -> 0L),
            KEY_USER_INPUT, Channels.base(() -> ""),
            KEY_MEMORY_CONTEXT, Channels.base(() -> ""),
            KEY_ROUTE, Channels.base(() -> ROUTE_CHAT),
            KEY_COMMENT_ANALYSIS, Channels.base(() -> ""),
            KEY_PRODUCT_CONTEXT, Channels.base(() -> ""),
            KEY_FINAL_TEXT, Channels.base(() -> "")
    );

    public MiyuGraphState(Map<String, Object> initData) {
        super(initData);
    }

    public String userInput() {
        return this.<String>value(KEY_USER_INPUT).orElse("");
    }

    public Long userId() {
        return this.<Long>value(KEY_USER_ID).orElse(0L);
    }

    public Long sessionId() {
        return this.<Long>value(KEY_SESSION_ID).orElse(0L);
    }

    public String route() {
        return this.<String>value(KEY_ROUTE).orElse(ROUTE_CHAT);
    }

    public String memoryContext() {
        return this.<String>value(KEY_MEMORY_CONTEXT).orElse("");
    }

    public String commentAnalysis() {
        return this.<String>value(KEY_COMMENT_ANALYSIS).orElse("");
    }

    public String productContext() {
        return this.<String>value(KEY_PRODUCT_CONTEXT).orElse("");
    }

    public String finalText() {
        return this.<String>value(KEY_FINAL_TEXT).orElse("");
    }

    @SuppressWarnings("unchecked")
    public List<ChatMessage> history() {
        return this.<List<ChatMessage>>value(KEY_HISTORY).orElseGet(ArrayList::new);
    }
}