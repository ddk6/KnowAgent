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
public class MiniMaxAdapter implements AudioProvider {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MiniMaxAdapter(
            @Value("${audio.minimax.base-url:https://api.minimax.chat/v1}") String baseUrl,
            @Value("${audio.minimax.api-key:}") String apiKey) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Override
    public AudioProviderType getType() {
        return AudioProviderType.MINIMAX;
    }

    @Override
    public byte[] synthesize(String text, Map<String, Object> params) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", "speech-02");
        body.put("text", text);

        String voiceId = params != null && params.containsKey("voiceId")
                ? (String) params.get("voiceId") : "male-qn-qingse";

        Map<String, Object> voiceSetting = new HashMap<>();
        voiceSetting.put("voice_id", voiceId);
        if (params != null && params.containsKey("speed")) {
            voiceSetting.put("speed", params.get("speed"));
        }
        body.put("voice_setting", voiceSetting);

        String outputFormat = params != null && params.containsKey("outputFormat")
                ? (String) params.get("outputFormat") : "mp3";
        Map<String, Object> audioSetting = new HashMap<>();
        audioSetting.put("format", outputFormat);
        audioSetting.put("sample_rate", 32000);
        body.put("audio_setting", audioSetting);

        String response = webClient.post()
                .uri("/t2a_v2")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode audioNode = root.path("data").path("audio");
            if (!audioNode.isMissingNode()) {
                return Base64.getDecoder().decode(audioNode.asText());
            }
            // If response contains audio_file hex
            JsonNode hexNode = root.path("audio_file");
            if (!hexNode.isMissingNode()) {
                return hexToBytes(hexNode.asText());
            }
            throw new RuntimeException("No audio data in MiniMax response: " + response);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse MiniMax response", e);
        }
    }

    private byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }
}
