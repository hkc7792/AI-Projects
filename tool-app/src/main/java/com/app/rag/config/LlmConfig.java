package com.app.rag.config;

import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties({OllamaLocalProperties.class, OllamaRemoteProperties.class})
public class LlmConfig {

    @Bean
    @Primary
    public OllamaApi localOllamaApi(OllamaLocalProperties props) {
        return OllamaApi.builder().baseUrl(props.getBaseUrl()).build();
    }

    @Bean
    @ConditionalOnProperty("ai.llm.remote.base-url")
    public OllamaApi remoteOllamaApi(OllamaRemoteProperties properties) {
        RestClient.Builder restClientBuilder = RestClient.builder()
                .defaultHeader("Authorization", "Bearer " + properties.getApiKey());

        return OllamaApi.builder()
                .baseUrl(properties.getBaseUrl())
                .restClientBuilder(restClientBuilder)
                .build();
    }

    // 1. Expose the local model
    @Bean
    @Primary
    public OllamaChatModel localChatModel(OllamaLocalProperties props, OllamaApi localOllamaApi) {
        OllamaOptions options = OllamaOptions.builder()
                .model(props.getModelName())
                .build();
        return OllamaChatModel.builder()
                .defaultOptions(options)
                .ollamaApi(localOllamaApi)
                .build();
    }

    // 2. Expose the remote model
    @Bean
    @ConditionalOnProperty("ai.llm.remote.base-url")
    public OllamaChatModel remoteChatModel(OllamaRemoteProperties properties, OllamaApi remoteOllamaApi) {

        OllamaOptions options = OllamaOptions.builder()
                .model(properties.getModelName())
                .build();
        return OllamaChatModel.builder()
                .ollamaApi(remoteOllamaApi)
                .defaultOptions(options)
                .build();
    }

}
