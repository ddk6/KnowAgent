package com.knowagent.engine;

import com.knowagent.model.dto.ExecutionRequest;

public interface NodeExecutor {

    String getSupportedType();

    Object execute(ExecutionContext context, ExecutionRequest.NodeDTO node, StreamEmitter emitter) throws Exception;
}
