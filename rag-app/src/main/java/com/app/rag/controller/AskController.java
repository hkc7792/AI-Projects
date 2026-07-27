package com.app.rag.controller;

import com.app.rag.service.KnowledgeAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ask")
public class AskController {

    public record AskRequest(String question) {}
    public record AskResponse(String answer) {}

    private final KnowledgeAssistantService assistantService;

    public AskController(KnowledgeAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping
    public ResponseEntity<AskResponse> ask(@RequestBody AskRequest request) {
        String answer = assistantService.ask(request.question());
        return ResponseEntity.ok(new AskResponse(answer));
    }
}
