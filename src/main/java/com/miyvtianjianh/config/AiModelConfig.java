package com.miyvtianjianh.config;

import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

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
}