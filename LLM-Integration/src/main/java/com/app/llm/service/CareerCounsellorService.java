package com.app.llm.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;

@Service
public class CareerCounsellorService {

    private final ChatClient chatClient;

    public CareerCounsellorService(ChatClient.Builder chatClientBuilder) {
        // Initialize ChatClient with basic system rules and Memory Advisor
        this.chatClient = chatClientBuilder
                .defaultSystem("You are an expert Career Counsellor. Provide insightful, practical, " +
                        "and encouraging career guidance based on the user's background and goals.")
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()))
                .build();

    }

    public String getChatResponse(String conversationId, String userMessage) {
        return this.chatClient.prompt()
                .user(userMessage)
                // The HTTP session ID will map to the chat memory context
                .advisors(advisorSpec -> advisorSpec.param("chat_memory_conversation_id", conversationId))
                .call()
                .content();
    }
}
