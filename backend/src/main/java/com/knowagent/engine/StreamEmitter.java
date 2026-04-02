package com.knowagent.engine;

import java.util.Map;

/**
 * Interface for emitting SSE stream events during workflow execution
 */
public interface StreamEmitter {

    void emit(String eventType, Map<String, Object> data);

    default void emitNodeStart(String nodeId, String nodeType) {
        emit("node_start", Map.of("nodeId", nodeId, "nodeType", nodeType));
    }

    default void emitNodeComplete(String nodeId, Object output) {
        emit("node_complete", Map.of("nodeId", nodeId, "data", output != null ? output : ""));
    }

    default void emitToken(String nodeId, String content) {
        emit("token", Map.of("nodeId", nodeId, "data", content));
    }

    default void emitAudioData(String nodeId, String audioUrl) {
        emit("audio_data", Map.of("nodeId", nodeId, "data", Map.of("audioUrl", audioUrl)));
    }

    default void emitExecutionComplete(String executionId) {
        emit("execution_complete", Map.of("executionId", executionId, "status", "COMPLETED"));
    }

    default void emitExecutionError(String message) {
        emit("execution_error", Map.of("data", message));
    }
}
