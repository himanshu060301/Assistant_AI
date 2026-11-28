package com.example.ai.assistant.demo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class OllamaService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;

    public OllamaService(
        RestClient ollamaRestClient,
        ObjectMapper objectMapper,
        @Value("${ollama.model}") String model) {

        this.restClient = ollamaRestClient;
        this.objectMapper = objectMapper;
        this.model = model;
    }

    public String ask(List<Map<String, String>> messages) {

        Map<String, Object> request = Map.of(
                "model", model,
                "messages", messages,
                "stream", false
        );

        String rawBody = restClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

        JsonNode response = null;
        try {
                response = objectMapper.readTree(rawBody);
        } catch (JsonMappingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
        } catch (JsonProcessingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
        }

        if (response == null ||
                !response.path("message").hasNonNull("content")) {
                throw new IllegalStateException(
                        "Ollama returned an empty response");
        }

        return response.path("message")
                .path("content")
                .asText();
    }


    public JsonNode askWithTools(
        List<Map<String, String>> messages,
        List<Map<String, Object>> tools) {

        Map<String, Object> request = Map.of(
            "model", model,
            "messages", messages,
            "tools", tools,
            "stream", false
        );

        String rawBody = restClient.post()
            .uri("/api/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(String.class);

        try {
                JsonNode response = objectMapper.readTree(rawBody);

                if (response == null || !response.has("message")) {
                throw new IllegalStateException(
                        "Ollama returned an invalid response");
                }

                return response;

        } catch (JsonProcessingException e) {
                throw new IllegalStateException(
                        "Failed to parse Ollama response", e);
        }
    }


        public JsonNode askForFinalResponse(
                List<Map<String, Object>> messages) {

        Map<String, Object> request = Map.of(
                "model", model,
                "messages", messages,
                "stream", false
        );

        String rawBody = restClient.post()
                .uri("/api/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);

        try {
                JsonNode response = objectMapper.readTree(rawBody);

                if (response == null || !response.has("message")) {
                throw new IllegalStateException(
                        "Ollama returned an invalid response");
                }

                return response;

        } catch (JsonProcessingException e) {
                throw new IllegalStateException(
                        "Failed to parse Ollama response", e);
        }
        }


}
