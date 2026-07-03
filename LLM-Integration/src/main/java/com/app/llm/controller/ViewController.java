package com.app.llm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Used strictly to resolve Thymeleaf views
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "chat"; // Renders chat.html template out of src/main/resources/templates/
    }
}
