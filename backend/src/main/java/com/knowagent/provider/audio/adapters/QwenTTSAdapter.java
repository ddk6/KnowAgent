package com.knowagent.provider.audio.adapters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowagent.model.enums.AudioProviderType;
import com.knowagent.provider.audio.AudioProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Component
public class QwenTTSAdapter implements AudioProvider {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QwenTTSAdapter(
            @Value("${audio.qwen-tts.base-url:https://dashscope.aliyuncs.com/api/v1}") String baseUrl,
            @Value("${audio.qwen-tts.api-key:}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public AudioProviderType getType() {
        return AudioProviderType.QWEN_TTS;
    }

    @Override
    public byte[] synthesize(String text, Map<String, Object> params) {
        String voice = params != null && params.containsKey("voiceId")
                ? (String) params.get("voiceId") : "aixia";

        Map<String, Object> body = new HashMap<>();
        body.put("model", "qwen3-tts-flash");

        Map<String, Object> input = new HashMap<>();
        input.put("text", text);
        input.put("voice", voice);
        body.put("input", input);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("format", "mp3");
        parameters.put("sample_rate", 24000);
        body.put("parameters", parameters);

        String response = webClient.post()
                .uri("/services/aigc/text2audio/generation")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode audioNode = root.path("output").path("audio");
            if (!audioNode.isMissingNode()) {
                String audioData = audioNode.asText();
                // Handle base64 encoded audio
                if (audioData.startsWith("data:")) {
                    audioData = audioData.substring(audioData.indexOf(",") + 1);
                }
                return Base64.getDecoder().decode(audioData);
            }
            throw new RuntimeException("No audio data in Qwen TTS response: " + response);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Qwen TTS response", e);
        }
    }
}
