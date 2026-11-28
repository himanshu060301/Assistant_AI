package com.example.ai.assistant.demo.service;

import com.example.ai.assistant.demo.entity.ConversationMessage;
import com.example.ai.assistant.demo.repository.ConversationMessageRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ConversationStore {

    private final ConversationMessageRepository repository;

    public ConversationStore(
            ConversationMessageRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveExchange(
            UUID conversationId,
            String question,
            String answer) {

        repository.save(
                new ConversationMessage(
                        conversationId,
                        "user",
                        question
                )
        );

        repository.save(
                new ConversationMessage(
                        conversationId,
                        "assistant",
                        answer
                )
        );
    }
}