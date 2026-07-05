package com.app.llm.service;

import com.app.llm.records.LLMRequest;
import com.app.llm.records.LLMResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ResumeBuilderService {

    private final ChatClient chatClient;

    public ResumeBuilderService(OllamaChatModel localChatModel) {

        ChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(5)
                .build();
        Advisor chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        this.chatClient = ChatClient.builder(localChatModel)
                .defaultSystem("You are a professional one-page resume builder.")
                .defaultAdvisors(chatMemoryAdvisor, new SimpleLoggerAdvisor())
                .build();
    }

    public LLMResponse.ResumeResponse buildResume(LLMRequest.ResumeRequest resumeRequest) {

        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template("""
                        Create a {profession} resume with {year} years of experience,
                        who wants to switch to {companyType} companies.
                        Their current job role is {jobRole}.
                        """)
                .variables(Map.of(
                        "profession", resumeRequest.profession(),
                        "year", resumeRequest.yearsOfExperience(),
                        "companyType", resumeRequest.companyType(),
                        "jobRole", resumeRequest.jobRole()
                ))
                .build();

        return chatClient.prompt(promptTemplate.render())
                .call()
                .entity(LLMResponse.ResumeResponse.class);
    }
}
