package com.miyvtianjianh.agent;

import com.miyvtianjianh.agent.node.ChatAgentNode;
import com.miyvtianjianh.agent.node.CommentAnalysisNode;
import com.miyvtianjianh.agent.node.LoadMemoryNode;
import com.miyvtianjianh.agent.node.MemoryWriterNode;
import com.miyvtianjianh.agent.node.SupervisorNode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.CompileConfig;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphStateException;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.action.AsyncEdgeAction;
import org.bsc.langgraph4j.langchain4j.serializer.std.LC4jStateSerializer;
import org.bsc.async.AsyncGenerator;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MiyuAgentGraph {

    private final LoadMemoryNode loadMemoryNode;
    private final SupervisorNode supervisorNode;
    private final ChatAgentNode chatAgentNode;
    private final CommentAnalysisNode commentAnalysisNode;
    private final MemoryWriterNode memoryWriterNode;

    private CompiledGraph<MiyuGraphState> compiledGraph;

    @PostConstruct
    void init() throws GraphStateException {
        StateGraph<MiyuGraphState> graph =
                new StateGraph<>(MiyuGraphState.SCHEMA, new LC4jStateSerializer<>(MiyuGraphState::new));

        graph.addNode(LoadMemoryNode.NAME, loadMemoryNode)
                .addNode(SupervisorNode.NAME, supervisorNode)
                .addNode(CommentAnalysisNode.NAME, commentAnalysisNode)
                .addNode(ChatAgentNode.NAME, chatAgentNode)
                .addNode(MemoryWriterNode.NAME, memoryWriterNode)
                .addEdge(StateGraph.START, LoadMemoryNode.NAME)
                .addEdge(LoadMemoryNode.NAME, SupervisorNode.NAME)
                .addConditionalEdges(SupervisorNode.NAME,
                        AsyncEdgeAction.edge_async(state -> {
                            String route = state.route();
                            return MiyuGraphState.ROUTE_COMMENT.equals(route)
                                    ? CommentAnalysisNode.NAME
                                    : ChatAgentNode.NAME;
                        }),
                        Map.of(CommentAnalysisNode.NAME, CommentAnalysisNode.NAME,
                                ChatAgentNode.NAME, ChatAgentNode.NAME))
                .addEdge(CommentAnalysisNode.NAME, ChatAgentNode.NAME)
                .addEdge(ChatAgentNode.NAME, MemoryWriterNode.NAME)
                .addEdge(MemoryWriterNode.NAME, StateGraph.END);

        this.compiledGraph = graph.compile(
                CompileConfig.builder().recursionLimit(10).build());

        log.info("蜜语多智能体图编译完成: nodes=[{}, {}, {}, {}, {}]",
                LoadMemoryNode.NAME, SupervisorNode.NAME,
                CommentAnalysisNode.NAME, ChatAgentNode.NAME, MemoryWriterNode.NAME);
    }

    public AsyncGenerator<NodeOutput<MiyuGraphState>> stream(Map<String, Object> inputs, Long sessionId) {
        return compiledGraph.stream(inputs,
                RunnableConfig.builder()
                        .threadId(sessionId == null ? "0" : String.valueOf(sessionId))
                        .build());
    }
}