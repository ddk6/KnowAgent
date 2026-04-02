package com.knowagent.provider.llm.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowagent.model.enums.LLMProviderType;
import com.knowagent.provider.llm.LLMProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.function.Consumer;

@Component
public class QwenAdapter implements LLMProvider {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QwenAdapter(
            @Value("${llm.qwen.base-url:https://dashscope.aliyuncs.com/compatible-mode/v1}") String baseUrl,
            @Value("${llm.qwen.api-key:}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public LLMProviderType getType() {
        return LLMProviderType.QWEN;
    }

    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList("qwen-plus", "qwen-turbo", "qwen-max");
    }

    @Override
    public String chat(String model, List<Map<String, String>> messages, Map<String, Object> params) {
        Map<String, Object> body = buildRequestBody(model, messages, params, false);
        String response = webClient.post()
                .uri("/chat/completions")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(response);
            return root.path("choices").path(0).path("message").path("content").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Qwen response", e);
        }
    }

    @Override
    public void chatStream(String model, List<Map<String, String>> messages, Map<String, Object> params,
                           Consumer<String> onToken, Runnable onComplete, Consumer<Throwable> onError) {
        Map<String, Object> body = buildRequestBody(model, messages, params, true);

        Flux<String> flux = webClient.post()
                .uri("/chat/completions")
                .bodyValue(body)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .retrieve()
                .bodyToFlux(String.class);

        flux.subscribe(
                data -> {
                    if ("[DONE]".equals(data.trim())) {
                        onComplete.run();
                        return;
                    }
                    try {
                        JsonNode root = objectMapper.readTree(data);
                        String content = root.path("choices").path(0).path("delta").path("content").asText("");
                        if (!content.isEmpty()) {
                            onToken.accept(content);
                        }
                    } catch (Exception ignored) {}
                },
                onError,
                onComplete
        );
    }

    private Map<String, Object> buildRequestBody(String model, List<Map<String, String>> messages,
                                                   Map<String, Object> params, boolean stream) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("stream", stream);
        if (params != null) {
            if (params.containsKey("temperature")) body.put("temperature", params.get("temperature"));
            if (params.containsKey("maxTokens")) body.put("max_tokens", params.get("maxTokens"));
            if (params.containsKey("topP")) body.put("top_p", params.get("topP"));
        }
        return body;
    }
}
