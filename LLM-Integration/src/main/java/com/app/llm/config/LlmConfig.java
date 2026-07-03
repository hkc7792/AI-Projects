package com.app.llm.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class LlmConfig {

    @Bean
    @Primary
    public OllamaApi localOllamaApi() {
        return new OllamaApi("http://localhost:11434");
    }

    @Bean
    @ConditionalOnProperty("ollama.remote.base-url")
    public OllamaApi remoteOllamaApi(OllamaRemoteProperties properties) {
        return new OllamaApi(properties.getBaseUrl());
    }

    // 1. Expose the local Model
    @Bean
    @Primary
    public OllamaChatModel localChatModel() {
        OllamaOptions options = OllamaOptions.builder()
                .model("qwen2.5-coder:1.5b")
                .build();
        return OllamaChatModel.builder()
                .defaultOptions(options)
                .ollamaApi(localOllamaApi())
                .build();

    }

    // 2. Expose the remote Model
    @Bean
    @ConditionalOnProperty("ollama.remote.base-url")
    public OllamaChatModel remoteChatModel(OllamaRemoteProperties properties) {
        OllamaApi remoteOllamaApi = new OllamaApi(properties.getBaseUrl());
        OllamaOptions options = OllamaOptions.builder()
                .model(properties.getModel())
                .build();
        return OllamaChatModel.builder().ollamaApi(remoteOllamaApi).defaultOptions(options).build();
    }

    // 3. Expose the high-level ChatClient for local use
    @Bean
    @Primary
    public ChatClient localChatClient() {
        return ChatClient.builder(localChatModel()).build();
    }

    // 4. Expose the high-level ChatClient for remote use
    @Bean
    @Qualifier("remoteChatClient")
    @ConditionalOnProperty("ollama.remote.base-url")
    public ChatClient remoteChatClient(@Qualifier("remoteChatModel") OllamaChatModel remoteChatModel) {
        return ChatClient.builder(remoteChatModel).build();
    }
}
