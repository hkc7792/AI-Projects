package com.app.llm.controller;

import com.app.llm.records.LLMRequest;
import com.app.llm.service.LLMService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel")
public class LLMController {

    private final LLMService llmService;

    public LLMController(LLMService llmService) {
        this.llmService = llmService;
    }

    @PostMapping("/guide")
    public String travelGuide(@RequestBody LLMRequest.TravelRequest travelRequest, HttpSession session) {
        return llmService.travelAgent(travelRequest, session);
    }
}
