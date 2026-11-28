package com.example.ai.assistant.demo.repository;

import com.example.ai.assistant.demo.entity.ConversationMessage;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ConversationMessageRepository
        extends JpaRepository<ConversationMessage, Long> {

    List<ConversationMessage>
    findTop20ByConversationIdOrderByIdDesc(UUID conversationId);
}
