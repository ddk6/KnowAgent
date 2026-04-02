package com.knowagent.engine.executors;

import com.knowagent.config.ProviderRegistry;
import com.knowagent.engine.ExecutionContext;
import com.knowagent.engine.NodeExecutor;
import com.knowagent.engine.StreamEmitter;
import com.knowagent.model.dto.ExecutionRequest;
import com.knowagent.provider.llm.LLMProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class LLMNodeExecutor implements NodeExecutor {

    private final ProviderRegistry providerRegistry;

    @Override
    public String getSupportedType() {
        return "LLM";
    }

    @Override
    public Object execute(ExecutionContext context, ExecutionRequest.NodeDTO node, StreamEmitter emitter) throws Exception {
        Map<String, Object> config = node.getConfig();
        if (config == null) config = Map.of();

        String providerType = node.getProviderType();
        if (providerType == null) providerType = (String) config.getOrDefault("providerType", "QWEN");

        String model = (String) config.getOrDefault("model", "qwen-plus");
        String systemPrompt = (String) config.getOrDefault("systemPrompt", "");
        boolean stream = Boolean.TRUE.equals(config.get("stream"));

        // Find the input text from the previous node in the chain
        String inputText = findInputText(context, node.getId());

        // Build messages
        List<Map<String, String>> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isEmpty()) {
            messages.add(Map.of("role", "system", "content", systemPrompt));
        }
        messages.add(Map.of("role", "user", "content", inputText));

        // Build params
        Map<String, Object> params = new HashMap<>();
        if (config.containsKey("temperature")) params.put("temperature", config.get("temperature"));
        if (config.containsKey("maxTokens")) params.put("maxTokens", config.get("maxTokens"));
        if (config.containsKey("topP")) params.put("topP", config.get("topP"));

        LLMProvider provider = providerRegistry.getLLMProvider(providerType);

        if (stream) {
            return executeStream(context, node, provider, model, messages, params, emitter);
        } else {
            String result = provider.chat(model, messages, params);
            context.setNodeOutput(node.getId(), result);
            return result;
        }
    }

    private String executeStream(ExecutionContext context, ExecutionRequest.NodeDTO node,
                                  LLMProvider provider, String model,
                                  List<Map<String, String>> messages, Map<String, Object> params,
                                  StreamEmitter emitter) throws InterruptedException {
        StringBuilder fullContent = new StringBuilder();
        CountDownLatch latch = new CountDownLatch(1);
        final Exception[] streamError = {null};

        provider.chatStream(model, messages, params,
                token -> {
                    fullContent.append(token);
                    emitter.emitToken(node.getId(), token);
                },
                latch::countDown,
                error -> {
                    streamError[0] = new RuntimeException(error);
                    latch.countDown();
                }
        );

        // Wait for stream completion with timeout
        boolean completed = latch.await(120, TimeUnit.SECONDS);
        if (!completed) {
            throw new RuntimeException("LLM stream timeout after 120 seconds");
        }
        if (streamError[0] != null) {
            throw new RuntimeException("LLM stream error", streamError[0]);
        }

        String result = fullContent.toString();
        context.setNodeOutput(node.getId(), result);
        return result;
    }

    private String findInputText(ExecutionContext context, String currentNodeId) {
        // Look through all node outputs to find the text from the upstream node
        Map<String, Object> outputs = context.getAllNodeOutputs();
        // Return the last string output found (the upstream node's output)
        String lastText = "";
        for (Object val : outputs.values()) {
            if (val instanceof String s && !s.isEmpty()) {
                lastText = s;
            }
        }
        return lastText;
    }
}
