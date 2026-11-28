package com.example.ai.assistant.demo.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.ai.assistant.demo.service.AiService;
import com.example.ai.assistant.demo.dto.AiRequest;
import com.example.ai.assistant.demo.dto.AiResponse;


import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public AiResponse ask(
            @Valid @RequestBody AiRequest request) {

        String answer =
                aiService.askQuestion(request.question());

        return new AiResponse(answer);
    }
}