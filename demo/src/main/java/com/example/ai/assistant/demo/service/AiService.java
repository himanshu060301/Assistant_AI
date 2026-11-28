package com.example.ai.assistant.demo.service;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class AiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.model}")
    private String model;

    public AiService(RestClient aiRestClient, ObjectMapper objectMapper) {
        this.restClient = aiRestClient;
        this.objectMapper = objectMapper;
    }

    public String askQuestion(String question) {

        // 1. Prepare Gemini request body
        Map<String, Object> request = Map.of("contents", List.of(
                Map.of(
                    "role", "user",
                    "parts", List.of(Map.of("text", question)
                    )
                )
            )
        );

        String responseBody = null; 

        try {
            // 2. Call Gemini API
            String rawBody = restClient.post()
                .uri("/v1beta/models/{model}:generateContent", model)
                .contentType(MediaType.APPLICATION_JSON)
                .header("x-goog-api-key", apiKey)
                .body(request)
                .retrieve()
                .body(String.class);

            JsonNode response = objectMapper.readTree(rawBody);
            // 3. Validate response
            if (response == null) {
                throw new AiServiceException("Empty response from Gemini");
            }

            // 4. Extract generated answer
            responseBody = extractAnswer(response);

        } catch (RestClientException ex) {

            throw new AiServiceException("Gemini API communication failed", ex);
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return responseBody;
    }

    private String extractAnswer(JsonNode response) {

        JsonNode candidates = response.path("candidates");

        if (!candidates.isArray() || candidates.isEmpty()) {
            throw new AiServiceException("Gemini did not return a response candidate");
        }

        JsonNode parts = candidates.get(0)
            .path("content")
            .path("parts");

        StringBuilder answer = new StringBuilder();

        for (JsonNode part : parts) {

            if (part.hasNonNull("text")) {
                answer.append(part.get("text").asText());
            }
        }

        if (answer.isEmpty()) {
            throw new AiServiceException(
                    "Gemini returned no text answer");
        }

        return answer.toString();
    }
}