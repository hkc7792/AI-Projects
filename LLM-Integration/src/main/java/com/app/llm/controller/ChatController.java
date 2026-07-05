package com.app.llm.controller;


import com.app.llm.records.LLMRequest;
import com.app.llm.records.LLMResponse;
import com.app.llm.service.CareerCounsellorService;
import com.app.llm.service.ResumeBuilderService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController // Returns raw data instead of template views
@RequestMapping("/api/chat")
@Slf4j
public class ChatController {

    private final ResumeBuilderService resumeBuilderService;
    private final CareerCounsellorService counsellorService;

    public ChatController(ResumeBuilderService resumeBuilderService, CareerCounsellorService counsellorService) {
        this.resumeBuilderService = resumeBuilderService;
        this.counsellorService = counsellorService;
    }

    // 1. Define a simple record matching the JSON structure {"message": "..."}
    public record ChatRequest(String message) {}

    @PostMapping("/career") // Dedicated API endpoint for asynchronous operations
    public ResponseEntity<Flux<String>> careerChat(@RequestBody ChatRequest chatRequest, HttpSession session) {
        // Leverages the persistent HTTP Session ID to lock the LLM memory context for this specific user
        return ResponseEntity.ok(counsellorService.getChatResponse(session.getId(), chatRequest.message()));
    }

    @PostMapping("/resume")
    public ResponseEntity<LLMResponse.ResumeResponse> buildResume(@RequestBody LLMRequest.ResumeRequest request) {
        try {
            LLMResponse.ResumeResponse response = resumeBuilderService.buildResume(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to generate resume for request: {}", request, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
