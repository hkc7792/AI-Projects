package com.app.llm.controller;


import com.app.llm.service.CareerCounsellorService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController // Returns raw data instead of template views
public class ChatController {

    private final CareerCounsellorService counsellorService;

    public ChatController(CareerCounsellorService counsellorService) {
        this.counsellorService = counsellorService;
    }

    // 1. Define a simple record matching the JSON structure {"message": "..."}
    public record ChatRequest(String message) {}

    @PostMapping("/api/chat") // Dedicated API endpoint for asynchronous operations
    public String handleChat(@RequestBody ChatRequest chatRequest, HttpSession session) {
        // Leverages the persistent HTTP Session ID to lock the LLM memory context for this specific user
        return counsellorService.getChatResponse(session.getId(), chatRequest.message);
    }
}
