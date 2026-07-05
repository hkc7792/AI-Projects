package com.app.llm.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Objects;

@Service
public class CareerCounsellorService {

    private final ChatClient localChatClient;
    private final ChatClient remoteChatClient;

    private record ChatClientConfig(String systemMsg, ChatMemory chatMemory, Advisor advisor){

        // Compact constructor — no parameter list, no explicit field assignments needed
        ChatClientConfig {
            Objects.requireNonNull(systemMsg, "systemMsg must not be null");
            Objects.requireNonNull(chatMemory, "chatMemory must not be null");
            Objects.requireNonNull(advisor, "advisor must not be null");

            if (systemMsg.isBlank()) {
                throw new IllegalArgumentException("systemMsg must not be blank");
            }

            // You can also normalize values before they're assigned:
            systemMsg = systemMsg.trim();
        }

    }

    public CareerCounsellorService(
            OllamaChatModel localChatModel,
            @Autowired(required = false) OllamaChatModel remoteChatModel) {

        // Local ChatClient — its own system prompt, own memory

        ChatClientConfig chatClientConfig = getChatClientConfig();

        this.localChatClient = ChatClient.builder(localChatModel)
                .defaultSystem(chatClientConfig.systemMsg())
                .defaultAdvisors(chatClientConfig.advisor(), new SimpleLoggerAdvisor())
                .build();

        // Remote ChatClient — only built if the remote model bean exists
        this.remoteChatClient = (remoteChatModel != null)
                ? ChatClient.builder(remoteChatModel)
                  .defaultSystem(chatClientConfig.systemMsg())
                  .defaultAdvisors(chatClientConfig.advisor(), new SimpleLoggerAdvisor())
                  .build()
                : null;
    }

    public Flux<String> getChatResponse(String conversationId, String userMessage) {
        return remoteChatClient.prompt()
                .user(userMessage)
                // The HTTP session ID will map to the chat memory context
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream().content();
    }

    private ChatClientConfig getChatClientConfig() {

        String sysMsg =  """
                        You are a career counsellor. Give practical, encouraging,
                        and specific advice based on the user's background and goals.
                        """;
        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(5)
                .build();

        Advisor chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        return new ChatClientConfig(sysMsg, chatMemory, chatMemoryAdvisor);
    }
}
