package com.knowagent.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowagent.engine.StreamEmitter;
import com.knowagent.engine.WorkflowEngine;
import com.knowagent.model.dto.ExecutionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@RestController
@RequestMapping("/api/v1/executions")
@RequiredArgsConstructor
public class ExecutionController {

    private final WorkflowEngine workflowEngine;
    private final ObjectMapper objectMapper;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamExecution(@RequestBody ExecutionRequest request) {
        SseEmitter sseEmitter = new SseEmitter(300_000L); // 5 min timeout

        StreamEmitter streamEmitter = new StreamEmitter() {
            @Override
            public void emit(String eventType, Map<String, Object> data) {
                try {
                    Map<String, Object> eventData = new java.util.HashMap<>(data);
                    eventData.put("type", eventType);
                    String json = objectMapper.writeValueAsString(eventData);
                    sseEmitter.send(SseEmitter.event()
                            .name("message")
                            .data(json, MediaType.APPLICATION_JSON));
                } catch (IOException e) {
                    log.warn("Failed to send SSE event: {}", e.getMessage());
                }
            }
        };

        executor.submit(() -> {
            try {
                workflowEngine.execute(request.getNodes(), request.getEdges(),
                        request.getInput(), streamEmitter);
                sseEmitter.complete();
            } catch (Exception e) {
                log.error("Stream execution failed", e);
                try {
                    streamEmitter.emitExecutionError(e.getMessage());
                    sseEmitter.complete();
                } catch (Exception ex) {
                    sseEmitter.completeWithError(ex);
                }
            }
        });

        sseEmitter.onTimeout(sseEmitter::complete);
        sseEmitter.onError(t -> log.warn("SSE error: {}", t.getMessage()));

        return sseEmitter;
    }
}
