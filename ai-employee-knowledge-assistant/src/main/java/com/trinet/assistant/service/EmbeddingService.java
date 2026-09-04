package com.trinet.assistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trinet.assistant.config.LlmProperties;
import com.trinet.assistant.exception.LlmServiceException;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Wraps calls to the LLM provider's embeddings endpoint.
 * Turns a piece of text into a list of floats (a "vector") that
 * captures its meaning, so we can later compare pieces of text by
 * how close their vectors are (cosine similarity).
 */
@Service
public class EmbeddingService {

    private final RestTemplate restTemplate;
    private final LlmProperties llmProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EmbeddingService(RestTemplate restTemplate, LlmProperties llmProperties) {
        this.restTemplate = restTemplate;
        this.llmProperties = llmProperties;
    }

    public List<Float> embed(String text) {
        if (llmProperties.getApiKey() == null || llmProperties.getApiKey().isBlank()) {
            throw new LlmServiceException("LLM_API_KEY is not configured. Set it as an environment variable before calling this endpoint.");
        }

        String url = llmProperties.getBaseUrl() + "/embeddings";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llmProperties.getApiKey());

        String body = """
                {
                  "model": "%s",
                  "input": %s
                }
                """.formatted(llmProperties.getEmbeddingModel(), objectMapper.valueToTree(text).toString());

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode vectorNode = root.path("data").get(0).path("embedding");

            List<Float> vector = new ArrayList<>();
            vectorNode.forEach(n -> vector.add((float) n.asDouble()));
            return vector;
        } catch (RestClientException | java.io.IOException ex) {
            throw new LlmServiceException("Failed to generate embedding from LLM provider: " + ex.getMessage(), ex);
        }
    }
}
