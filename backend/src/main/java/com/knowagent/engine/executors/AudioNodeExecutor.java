package com.knowagent.engine.executors;

import com.knowagent.config.ProviderRegistry;
import com.knowagent.engine.ExecutionContext;
import com.knowagent.engine.NodeExecutor;
import com.knowagent.engine.StreamEmitter;
import com.knowagent.model.dto.ExecutionRequest;
import com.knowagent.provider.audio.AudioProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AudioNodeExecutor implements NodeExecutor {

    private final ProviderRegistry providerRegistry;

    @Value("${audio-storage.path:./audio-output}")
    private String audioStoragePath;

    @Override
    public String getSupportedType() {
        return "AUDIO";
    }

    @Override
    public Object execute(ExecutionContext context, ExecutionRequest.NodeDTO node, StreamEmitter emitter) throws Exception {
        Map<String, Object> config = node.getConfig();
        if (config == null) config = Map.of();

        String providerType = node.getProviderType();
        if (providerType == null) providerType = (String) config.getOrDefault("providerType", "MINIMAX");

        // Find input text from previous node
        String inputText = findInputText(context);

        AudioProvider provider = providerRegistry.getAudioProvider(providerType);
        byte[] audioData = provider.synthesize(inputText, config);

        // Save audio file
        String format = (String) config.getOrDefault("outputFormat", "mp3");
        String fileName = UUID.randomUUID() + "." + format;
        String audioUrl = saveAudioFile(audioData, fileName);

        emitter.emitAudioData(node.getId(), audioUrl);
        context.setNodeOutput(node.getId(), audioUrl);
        return audioUrl;
    }

    private String findInputText(ExecutionContext context) {
        Map<String, Object> outputs = context.getAllNodeOutputs();
        String lastText = "";
        for (Object val : outputs.values()) {
            if (val instanceof String s && !s.isEmpty() && !s.startsWith("/api/")) {
                lastText = s;
            }
        }
        return lastText;
    }

    private String saveAudioFile(byte[] audioData, String fileName) throws IOException {
        Path dir = Paths.get(audioStoragePath);
        Files.createDirectories(dir);
        Path filePath = dir.resolve(fileName);
        Files.write(filePath, audioData);
        return "/api/v1/audio/" + fileName;
    }
}
