package com.finpilot.ai;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class OpenAiCompatibleClient implements AiClient {
    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiCompatibleClient(RestClient.Builder builder,
                                  @Value("${app.ai.base-url:}") String baseUrl,
                                  @Value("${app.ai.api-key:}") String apiKey,
                                  @Value("${app.ai.model:}") String model) {
        this.restClient = builder.baseUrl(baseUrl.isBlank() ? "https://api.openai.com/v1" : baseUrl).build();
        this.apiKey = apiKey;
        this.model = model.isBlank() ? "gpt-4o-mini" : model;
    }

    @Override
    public String complete(String prompt) {
        if (apiKey.isBlank()) throw new IllegalStateException("Configure LLM_API_KEY before requesting AI completions");
        Map<?, ?> response = restClient.post().uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON).header("Authorization", "Bearer " + apiKey)
                .body(Map.of("model", model, "messages", java.util.List.of(Map.of("role", "user", "content", prompt))))
                .retrieve().body(Map.class);
        if (response == null || !(response.get("choices") instanceof java.util.List<?> choices) || choices.isEmpty())
            throw new IllegalStateException("LLM provider returned no completion");
        Object message = ((Map<?, ?>) choices.get(0)).get("message");
        if (!(message instanceof Map<?, ?> content) || !(content.get("content") instanceof String text))
            throw new IllegalStateException("LLM provider returned an invalid completion");
        return text;
    }
}
