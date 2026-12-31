package com.miyvtianjianh.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class AiModelConfig {

    @Value("${ai.chat.base-url}")
    private String baseUrl;

    @Value("${ai.chat.api-key}")
    private String apiKey;

    @Value("${ai.chat.model-name}")
    private String modelName;

    @Value("${ai.chat.temperature}")
    private Double temperature;

    @Value("${ai.chat.max-tokens}")
    private Integer maxTokens;

    @Value("${ai.chat.timeout-seconds}")
    private Long timeoutSeconds;

    @Value("${ai.embedding.base-url:http://localhost:11434/v1}")
    private String embeddingBaseUrl;

    @Value("${ai.embedding.model-name:qwen3-embedding:0.6b}")
    private String embeddingModelName;

    @Value("${ai.embedding.timeout-seconds:30}")
    private Long embeddingTimeoutSeconds;

    @Value("${ai.embedding.max-retries:1}")
    private Integer embeddingMaxRetries;

    @Bean
    public StreamingChatModel streamingChatModel() {
        return OpenAiStreamingChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    @Bean
    public ChatModel chatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.3)
                .maxTokens(600)
                .timeout(Duration.ofSeconds(30))
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return OpenAiEmbeddingModel.builder()
                .baseUrl(embeddingBaseUrl)
                .apiKey("ollama")
                .modelName(embeddingModelName)
                .timeout(Duration.ofSeconds(embeddingTimeoutSeconds))
                .maxRetries(embeddingMaxRetries)
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    @Bean("agentExecutor")
    public Executor agentExecutor() {
        AtomicInteger counter = new AtomicInteger(1);
        return new ThreadPoolExecutor(
                4, 8, 60L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(200),
                runnable -> {
                    Thread t = new Thread(runnable, "miyu-agent-" + counter.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
    }
}