package com.app.llm.service;


import com.app.llm.controller.LLMController;
import com.app.llm.records.LLMRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class LLMService {

    private final ChatClient localChatClient;


    public LLMService(OllamaChatModel localChatModel) {
        // Local ChatClient — its own system prompt, own memory
        this.localChatClient = ChatClient.builder(localChatModel)
                .defaultSystem("""
                       You are a helpful travel agent providing information about cities.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(
                        MessageWindowChatMemory.builder()
                                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                                .maxMessages(5)
                                .build()
                ).build(), new SimpleLoggerAdvisor())
                .build();
    }

    public String travelAgent(LLMRequest.TravelRequest travelRequest, HttpSession session) {
        String userQuery = """
                You are a travel agent. 
                Provide information about the {city} and {country} specified by the user.          
                """;
        PromptTemplate promptTemplate =PromptTemplate.builder().template(userQuery).
                variables(Map.of("city", travelRequest.city(), "country", travelRequest.country())).build();

        return localChatClient
                .prompt(promptTemplate.render())
                .advisors(adv->{adv.param(ChatMemory.CONVERSATION_ID, session.getId());})
                .call()
                .content();
    }
}
