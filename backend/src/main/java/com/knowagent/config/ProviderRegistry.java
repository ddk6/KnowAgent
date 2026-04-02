package com.knowagent.config;

import com.knowagent.model.enums.AudioProviderType;
import com.knowagent.model.enums.LLMProviderType;
import com.knowagent.provider.audio.AudioProvider;
import com.knowagent.provider.llm.LLMProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class ProviderRegistry {

    private final Map<LLMProviderType, LLMProvider> llmProviders = new EnumMap<>(LLMProviderType.class);
    private final Map<AudioProviderType, AudioProvider> audioProviders = new EnumMap<>(AudioProviderType.class);

    @Autowired(required = false)
    public void registerLLMProviders(List<LLMProvider> providers) {
        if (providers != null) {
            providers.forEach(p -> llmProviders.put(p.getType(), p));
        }
    }

    @Autowired(required = false)
    public void registerAudioProviders(List<AudioProvider> providers) {
        if (providers != null) {
            providers.forEach(p -> audioProviders.put(p.getType(), p));
        }
    }

    public LLMProvider getLLMProvider(LLMProviderType type) {
        LLMProvider provider = llmProviders.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("LLM Provider not found: " + type);
        }
        return provider;
    }

    public LLMProvider getLLMProvider(String typeName) {
        return getLLMProvider(LLMProviderType.valueOf(typeName));
    }

    public AudioProvider getAudioProvider(AudioProviderType type) {
        AudioProvider provider = audioProviders.get(type);
        if (provider == null) {
            throw new IllegalArgumentException("Audio Provider not found: " + type);
        }
        return provider;
    }

    public AudioProvider getAudioProvider(String typeName) {
        return getAudioProvider(AudioProviderType.valueOf(typeName));
    }
}
