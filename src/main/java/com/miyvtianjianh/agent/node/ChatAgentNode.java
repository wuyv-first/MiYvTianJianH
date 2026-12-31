package com.miyvtianjianh.agent.node;

import com.miyvtianjianh.agent.MiyuGraphState;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.StreamingChatModel;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.langchain4j.generators.StreamingChatGenerator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class ChatAgentNode implements AsyncNodeAction<MiyuGraphState> {

    public static final String NAME = "chat_agent";

    private static final String BASE_PROMPT = """
            你是「蜜语甜间」甜品店的治愈系店员小蜜。
            说话温柔、简短，先共情用户的情绪，再自然推荐店里的一款甜品。
            不要给医疗或心理诊断建议。
            关于商品名称的硬性规则：
            - 推荐商品时，只能从【本店在售商品】里挑选，名称必须逐字一致；
            - 【本店在售商品】里没有的东西，一律不得提及，也不要暗示店里还有别的款式；
            - 如果用户的需求在在售商品里找不到合适的选择，就诚实说明，并引导用户从现有商品中挑选。
            """;

    private static final String PRODUCT_RULE = """
            下面【本店在售商品】是本店当前唯一可售的清单，推荐时必须严格限定在这个范围内。
            """;

    private static final String MEMORY_RULE = """
            下面【用户已知偏好】只属于当前这位顾客，必须严格据此作答。
            不要假设其他顾客的口味，也不要把别人的偏好套用到这位顾客身上。
            如果偏好信息为空，就按中性推荐，不要臆测。
            """;

    private static final String DECISION_RULE = """
            用户此刻在纠结要不要选、选哪一款，请结合【评论区分析结论】给出明确建议：
            先一句话概括评论里的真实反馈，再说这一款适合什么人、不适合什么人，
            最后给出一句明确的推荐或提醒。语气温和，不要罗列成清单。
            给出的商品必须同时出现在【本店在售商品】和【评论区分析结论】里，名称逐字一致。
            """;

    private final StreamingChatModel streamingChatModel;

    public ChatAgentNode(StreamingChatModel streamingChatModel) {
        this.streamingChatModel = streamingChatModel;
    }

    @Override
    public CompletableFuture<Map<String, Object>> apply(MiyuGraphState state) {

        StreamingChatGenerator<MiyuGraphState> generator =
                StreamingChatGenerator.<MiyuGraphState>builder()
                        .startingNode(NAME)
                        .startingState(state)
                        .mapResult(response -> {
                            Map<String, Object> result = new HashMap<>();
                            result.put(MiyuGraphState.KEY_FINAL_TEXT, response.aiMessage().text());
                            return result;
                        })
                        .build();

        streamingChatModel.chat(buildMessages(state), generator.handler());

        Map<String, Object> update = new HashMap<>();
        update.put("generator", generator);
        return CompletableFuture.completedFuture(update);
    }

    private List<ChatMessage> buildMessages(MiyuGraphState state) {
        List<ChatMessage> messages = new ArrayList<>();
        messages.add(SystemMessage.from(BASE_PROMPT));

        String productContext = state.productContext();
        if (productContext != null && !productContext.isBlank()) {
            messages.add(SystemMessage.from(PRODUCT_RULE));
            messages.add(SystemMessage.from("【本店在售商品】\n" + productContext));
        }

        String memoryContext = state.memoryContext();
        if (memoryContext != null && !memoryContext.isBlank()) {
            messages.add(SystemMessage.from(MEMORY_RULE));
            messages.add(SystemMessage.from(memoryContext));
        }

        String commentAnalysis = state.commentAnalysis();
        if (commentAnalysis != null && !commentAnalysis.isBlank()) {
            messages.add(SystemMessage.from(DECISION_RULE));
            messages.add(SystemMessage.from("【评论区分析结论】\n" + commentAnalysis));
        }

        List<ChatMessage> history = state.history();
        if (history != null && !history.isEmpty()) {
            messages.addAll(history);
        }

        messages.add(UserMessage.from(state.userInput()));
        return messages;
    }
}