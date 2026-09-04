package com.trinet.assistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trinet.assistant.config.LlmProperties;
import com.trinet.assistant.exception.LlmServiceException;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Wraps calls to the LLM provider's chat completion endpoint.
 * Used both by the RAG pipeline (to turn retrieved context + question
 * into a final answer) and by the agent (to decide which tool to call).
 */
@Service
public class LlmService {

    private final RestTemplate restTemplate;
    private final LlmProperties llmProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LlmService(RestTemplate restTemplate, LlmProperties llmProperties) {
        this.restTemplate = restTemplate;
        this.llmProperties = llmProperties;
    }

    /**
     * Sends a system prompt + user prompt to the chat model and returns the plain text reply.
     */
    public String chat(String systemPrompt, String userPrompt) {
        if (llmProperties.getApiKey() == null || llmProperties.getApiKey().isBlank()) {
            throw new LlmServiceException("LLM_API_KEY is not configured. Set it as an environment variable before calling this endpoint.");
        }

        String url = llmProperties.getBaseUrl() + "/chat/completions";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llmProperties.getApiKey());

        com.fasterxml.jackson.databind.node.ObjectNode root = objectMapper.createObjectNode();
        root.put("model", llmProperties.getChatModel());
        root.put("temperature", 0.2);

        com.fasterxml.jackson.databind.node.ArrayNode messages = root.putArray("messages");
        messages.addObject().put("role", "system").put("content", systemPrompt);
        messages.addObject().put("role", "user").put("content", userPrompt);

        HttpEntity<String> request = new HttpEntity<>(root.toString(), headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            JsonNode responseRoot = objectMapper.readTree(response.getBody());
            return responseRoot.path("choices").get(0).path("message").path("content").asText();
        } catch (RestClientException | java.io.IOException ex) {
            throw new LlmServiceException("Failed to get a response from the LLM provider: " + ex.getMessage(), ex);
        }
    }
}
