package com.example.ai.assistant.demo.controller;

import com.example.ai.assistant.demo.model.ChatRequest;
import com.example.ai.assistant.demo.model.ChatResponse;
import com.example.ai.assistant.demo.service.ConversationService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jarvis")
public class ChatController {

    private final ConversationService conversationService;

    public ChatController(
            ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request) {

        return conversationService.chat(request);
    }
}