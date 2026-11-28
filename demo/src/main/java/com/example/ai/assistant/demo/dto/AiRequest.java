package com.example.ai.assistant.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record AiRequest(
    @NotBlank(message = "Question cannot be empty")
    String question
) {}
