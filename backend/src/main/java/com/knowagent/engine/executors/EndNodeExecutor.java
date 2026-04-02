package com.knowagent.engine.executors;

import com.knowagent.engine.ExecutionContext;
import com.knowagent.engine.NodeExecutor;
import com.knowagent.engine.StreamEmitter;
import com.knowagent.model.dto.ExecutionRequest;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EndNodeExecutor implements NodeExecutor {

    @Override
    public String getSupportedType() {
        return "END";
    }

    @Override
    public Object execute(ExecutionContext context, ExecutionRequest.NodeDTO node, StreamEmitter emitter) {
        // End node collects all outputs
        Map<String, Object> allOutputs = context.getAllNodeOutputs();
        context.setNodeOutput(node.getId(), allOutputs);
        return allOutputs;
    }
}
