package com.app.llm.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class CareerCounsellorService {

    private final ChatClient localChatClient;
    private final ChatClient remoteChatClient;

    public CareerCounsellorService(
            OllamaChatModel localChatModel,
            @Autowired(required = false) OllamaChatModel remoteChatModel) {

        // Local ChatClient — its own system prompt, own memory
        this.localChatClient = ChatClient.builder(localChatModel)
                .defaultSystem("""
                        You are a career counsellor. Give practical, encouraging,
                        and specific advice based on the user's background and goals.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(
                        MessageWindowChatMemory.builder()
                                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                                .maxMessages(5)
                                .build()
                ).build())
                .build();

        // Remote ChatClient — only built if the remote model bean exists
        this.remoteChatClient = (remoteChatModel != null)
                ? ChatClient.builder(remoteChatModel)
                  .defaultSystem("""
                                You are a career counsellor with access to a large-scale
                                reasoning model. Use deeper analysis for complex,
                                multi-step career decisions.
                                """)
                  .defaultAdvisors(MessageChatMemoryAdvisor.builder(
                          MessageWindowChatMemory.builder()
                          .chatMemoryRepository(new InMemoryChatMemoryRepository())
                          .maxMessages(5)
                          .build()
                  ).build())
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
}
