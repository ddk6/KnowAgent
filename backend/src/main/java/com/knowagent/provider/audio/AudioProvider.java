package com.knowagent.provider.audio;

import com.knowagent.model.enums.AudioProviderType;

import java.util.Map;

public interface AudioProvider {

    AudioProviderType getType();

    /**
     * Synthesize text to audio bytes
     * @param text text to synthesize
     * @param params voice settings (voiceId, speed, etc.)
     * @return audio data bytes
     */
    byte[] synthesize(String text, Map<String, Object> params);
}
