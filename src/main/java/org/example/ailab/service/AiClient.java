package org.example.ailab.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiClient {

    private final RestClient restClient;

    private final Logger log = org.slf4j.LoggerFactory.getLogger(AiClient.class);

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Value("${openrouter.model}")
    private String model;

    public AiClient(@Value("${openrouter.api.url}") String baseUrl, RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl(baseUrl)
                .build();
    }

    @Retryable(
            includes     = { Exception.class },
            maxRetries   = 2,
            delay        = 1000,
            multiplier   = 2
    )
    public String sendMessage(String systemPrompt,
                              List<Map<String, String>> history) {

        // Build message list: system prompt + history
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.addAll(history);

        // Build request body
        Map<String, Object> body = Map.of(
                "model",    model,
                "messages", messages
        );

        // Call AI API
        log.info("Sending to OpenRouter: {}", messages);
        Map response = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        // Parse response
        var choices = (List) response.get("choices");
        var choice  = (Map) choices.get(0);
        var message = (Map) choice.get("message");
        return (String) message.get("content");
    }
}