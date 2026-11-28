
package com.example.ai.assistant.demo.service;

import com.example.ai.assistant.demo.entity.ConversationMessage;
import com.example.ai.assistant.demo.model.ChatRequest;
import com.example.ai.assistant.demo.model.ChatResponse;
import com.example.ai.assistant.demo.repository.ConversationMessageRepository;
import com.example.ai.assistant.demo.tools.CalculatorTool;
import com.example.ai.assistant.demo.tools.DateTimeTool;
import com.example.ai.assistant.demo.tools.JarvisToolDefinitions;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class ConversationService {

    private final ConversationMessageRepository repository;
    private final ConversationStore conversationStore;
    private final OllamaService ollamaService;
    private final JarvisToolDefinitions jarvisToolDefinitions;
    private final CalculatorTool calculatorTool;
    private final DateTimeTool dateTimeTool;
    private final ObjectMapper objectMapper;

    private final String systemPrompt;

    public ConversationService(
            ConversationMessageRepository repository,
            ConversationStore conversationStore,
            OllamaService ollamaService,
            JarvisToolDefinitions jarvisToolDefinitions,
            CalculatorTool calculatorTool,
            DateTimeTool dateTimeTool,
            ObjectMapper objectMapper,
            @Value("classpath:prompts/jarvis-system-prompt.txt")
            Resource systemPromptResource) {

        this.repository = repository;
        this.conversationStore = conversationStore;
        this.ollamaService = ollamaService;
        this.jarvisToolDefinitions = jarvisToolDefinitions;
        this.calculatorTool = calculatorTool;
        this.dateTimeTool = dateTimeTool;
        this.objectMapper = objectMapper;

        try {
            this.systemPrompt = new String(
                    systemPromptResource.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load Jarvis system prompt", e
            );
        }
    }

    public ChatResponse chat(ChatRequest request) {

        UUID conversationId = request.conversationId() == null
                ? UUID.randomUUID()
                : request.conversationId();

        // 1. Load previous conversation messages
        List<ConversationMessage> history =
                new ArrayList<>(
                        repository.findTop20ByConversationIdOrderByIdDesc(
                                conversationId
                        )
                );

        // 2. Restore chronological order
        Collections.reverse(history);

        // 3. Build conversation context
        List<Map<String, String>> messages =
                new ArrayList<>();

        messages.add(Map.of(
                "role", "system",
                "content", systemPrompt
        ));

        for (ConversationMessage message : history) {
            messages.add(Map.of(
                    "role", message.getRole(),
                    "content", message.getContent()
            ));
        }

        // 4. Add current user message
        messages.add(Map.of(
                "role", "user",
                "content", request.message()
        ));

        // 5. Ask Qwen3 to select a tool
        JsonNode response = ollamaService.askWithTools(
                messages,
                jarvisToolDefinitions.getTools()
        );

        JsonNode assistantMessage = response.path("message");
        JsonNode toolCalls = assistantMessage.path("tool_calls");

        System.out.println("========== JARVIS DEBUG ==========");
        System.out.println("Initial AI response:");
        System.out.println(assistantMessage.toPrettyString());
        System.out.println("Tool calls: " + toolCalls);
        System.out.println("==================================");

        String answer;

        // 6. Check whether Qwen3 requested a tool
        if (toolCalls.isArray() && !toolCalls.isEmpty()) {

            // Preserve original conversation messages
            List<Map<String, Object>> agentMessages =
                    new ArrayList<>();

            for (Map<String, String> message : messages) {
                agentMessages.add(new HashMap<>(message));
            }

            // Preserve assistant tool-call message
            Map<String, Object> assistantMap =
                    objectMapper.convertValue(
                            assistantMessage,
                            new TypeReference<Map<String, Object>>() {}
                    );

            agentMessages.add(assistantMap);

            // 7. Execute requested tools
            for (JsonNode toolCall : toolCalls) {

                String toolName = toolCall
                        .path("function")
                        .path("name")
                        .asText();

                JsonNode arguments = toolCall
                        .path("function")
                        .path("arguments");

                String toolResult;

                if ("calculator".equals(toolName)) {

                    // Validate calculator arguments
                    if (!arguments.path("a").isNumber()
                            || !arguments.path("b").isNumber()
                            || !arguments.path("operation").isTextual()) {
                        throw new IllegalArgumentException(
                                "Invalid calculator arguments"
                        );
                    }

                    BigDecimal a = arguments.path("a").decimalValue();
                    BigDecimal b = arguments.path("b").decimalValue();

                    String operation = arguments
                            .path("operation")
                            .asText();

                    BigDecimal result = calculatorTool.calculate(
                            a, b, operation
                    );

                    toolResult = result.toPlainString();

                } else if ("get_current_datetime".equals(toolName)) {

                    // Execute DateTimeTool
                    toolResult = dateTimeTool.getCurrentDateTime();

                } else {

                    throw new IllegalArgumentException(
                            "Unsupported tool: " + toolName
                    );
                }

                System.out.println(
                        "Tool executed: " + toolName
                                + ", Result: " + toolResult
                );

                // 8. Send tool result back to Qwen3
                Map<String, Object> toolMessage = Map.of(
                        "role", "tool",
                        "tool_name", toolName,
                        "content", toolResult
                );

                agentMessages.add(toolMessage);
            }

            // 9. Ask Qwen3 for final natural-language response
            JsonNode finalResponse =
                    ollamaService.askForFinalResponse(agentMessages);

            answer = finalResponse.path("message")
                    .path("content")
                    .asText();

            System.out.println("========== FINAL AI RESPONSE ==========");
            System.out.println(answer);
            System.out.println("=======================================");

            if (answer.isBlank()) {
                throw new IllegalStateException(
                        "Qwen3 returned an empty final response"
                );
            }

        } else {

            // Normal response without tool execution
            answer = assistantMessage.path("content").asText();

        }

        // 10. Persist conversation
        conversationStore.saveExchange(
                conversationId,
                request.message(),
                answer
        );

        // 11. Return response
        return new ChatResponse(conversationId, answer);
    }
}
