package com.miyvtianjianh.agent.node;

import com.miyvtianjianh.agent.MiyuGraphState;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
public class SupervisorNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "supervisor";

    private static final Set<String> DECISION_HINTS = Set.of(
            "评价", "口碑", "好评", "差评", "评论", "大家怎么说",
            "别人觉得", "值不值得", "值不值", "值得买", "值得吗",
            "好吃吗", "好吃么", "好喝吗", "好喝么", "踩雷", "难吃",
            "推荐吗", "推荐哪", "选哪个", "哪个好", "哪个更", "怎么选",
            "对比", "纠结", "怎么样", "如何", "甜不甜", "会不会腻",
            "适合我", "能喝吗", "能吃吗", "试过吗", "有人试过",
            "一般", "普通", "中规中矩", "没什么特别", "没有特别",
            "平淡", "无感", "凑合", "还行", "翻车",
            "好喝", "难喝", "酸不酸", "正宗", "踩坑");

    private static final String ROUTER_PROMPT = """
            你是意图路由器。判断用户这条消息是否需要参考本店评论区真实反馈与商品描述来回答。
            只输出一个单词：
            COMMENT —— 用户在评估、挑选或比较商品。典型说法：「这个怎么样」「好喝吗」
                       「值不值得」「推荐哪款」「我该选哪个」「A 和 B 哪个好」
                       「会不会太甜」「有人试过吗」。只要用户在替自己做选择、
                       想了解别人的真实体验，就输出 COMMENT。
            CHAT —— 其余情况：纯情绪倾诉、打招呼、点单操作、营业时间、订单物流、
                    闲聊寒暄等，不需要商品好坏判断的内容。
            不要输出任何解释、标点或多余文字。
            """;

    private final ChatModel chatModel;

    public SupervisorNode(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {
        String input = state.userInput();
        String route = decide(input);
        Map<String, Object> update = new HashMap<>();
        update.put(MiyuGraphState.KEY_ROUTE, route);
        return CompletableFuture.completedFuture(update);
    }

    private String decide(String input) {
        if (input == null || input.isBlank()) return MiyuGraphState.ROUTE_CHAT;

        if (DECISION_HINTS.stream().anyMatch(input::contains)) {
            return MiyuGraphState.ROUTE_COMMENT;
        }

        try {
            String verdict = chatModel.chat(List.of(
                    SystemMessage.from(ROUTER_PROMPT),
                    UserMessage.from(input)
            )).aiMessage().text();

            if (verdict != null && verdict.toUpperCase().contains("COMMENT")) {
                return MiyuGraphState.ROUTE_COMMENT;
            }
        } catch (Exception e) {
            log.warn("总控路由判定失败，降级为普通对话", e);
        }
        return MiyuGraphState.ROUTE_CHAT;
    }
}