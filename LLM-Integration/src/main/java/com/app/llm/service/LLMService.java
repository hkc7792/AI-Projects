package com.app.llm.service;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

@Service
public class LLMService {

    private final ChatClient chatClient;
    private final ChatModel chatModel;

    public LLMService(ChatClient chatClient, ChatModel chatModel) {
        this.chatClient = chatClient;
        this.chatModel = chatModel;
    }

    public String travelAgent() {
        String systemMessage = "You are a helpful travel agent providing information about cities.";
        String userQuery = "Tell me about bengaluru";

        // Using OllamaOptions to set the role, though system prompts are the standard way
        Prompt prompt = new Prompt(userQuery,chatModel.getDefaultOptions());

        return chatClient.prompt(prompt).system(systemMessage).advisors(new SimpleLoggerAdvisor()).call()
                .content();
    }
}
