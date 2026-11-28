package com.example.ai.assistant.demo.model;

import java.util.UUID;

public record ChatResponse(UUID conversationId,String reply) {}
