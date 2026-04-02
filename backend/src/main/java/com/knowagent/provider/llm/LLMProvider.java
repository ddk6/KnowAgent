package com.knowagent.provider.llm;

import com.knowagent.model.enums.LLMProviderType;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public interface LLMProvider {

    LLMProviderType getType();

    List<String> getSupportedModels();

    String chat(String model, List<Map<String, String>> messages, Map<String, Object> params);

    void chatStream(String model, List<Map<String, String>> messages, Map<String, Object> params,
                    Consumer<String> onToken, Runnable onComplete, Consumer<Throwable> onError);
}
