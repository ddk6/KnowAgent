package com.knowagent.engine.executors;

import com.knowagent.engine.ExecutionContext;
import com.knowagent.engine.NodeExecutor;
import com.knowagent.engine.StreamEmitter;
import com.knowagent.model.dto.ExecutionRequest;
import org.springframework.stereotype.Component;

@Component
public class InputNodeExecutor implements NodeExecutor {

    @Override
    public String getSupportedType() {
        return "INPUT";
    }

    @Override
    public Object execute(ExecutionContext context, ExecutionRequest.NodeDTO node, StreamEmitter emitter) {
        // Input node just passes through the user input
        Object userInput = context.getVariable("userInput");
        String text = userInput != null ? userInput.toString() : "";
        context.setNodeOutput(node.getId(), text);
        return text;
    }
}
