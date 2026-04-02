package com.knowagent.engine;

import com.knowagent.model.dto.ExecutionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowEngine {

    private final List<NodeExecutor> nodeExecutors;

    private Map<String, NodeExecutor> executorMap;

    private Map<String, NodeExecutor> getExecutorMap() {
        if (executorMap == null) {
            executorMap = new HashMap<>();
            for (NodeExecutor executor : nodeExecutors) {
                executorMap.put(executor.getSupportedType(), executor);
            }
        }
        return executorMap;
    }

    /**
     * Execute a workflow with the given nodes, edges, and input
     */
    public void execute(List<ExecutionRequest.NodeDTO> nodes, List<ExecutionRequest.EdgeDTO> edges,
                        Map<String, Object> input, StreamEmitter emitter) {
        String executionId = UUID.randomUUID().toString();
        ExecutionContext context = new ExecutionContext(executionId);

        // Set user input
        if (input != null && input.containsKey("text")) {
            context.setVariable("userInput", input.get("text"));
        }

        try {
            // Build execution order (topological sort)
            List<ExecutionRequest.NodeDTO> executionOrder = topologicalSort(nodes, edges);

            // Execute nodes in order
            for (ExecutionRequest.NodeDTO node : executionOrder) {
                if (context.isCancelled()) {
                    emitter.emitExecutionError("Execution cancelled");
                    return;
                }

                String nodeType = node.getType();
                NodeExecutor executor = getExecutorMap().get(nodeType);
                if (executor == null) {
                    log.warn("No executor found for node type: {}", nodeType);
                    continue;
                }

                emitter.emitNodeStart(node.getId(), nodeType);

                try {
                    Object result = executor.execute(context, node, emitter);
                    emitter.emitNodeComplete(node.getId(), result);
                } catch (Exception e) {
                    log.error("Node execution failed: {} - {}", node.getId(), e.getMessage(), e);
                    emitter.emitExecutionError("Node " + node.getLabel() + " failed: " + e.getMessage());
                    return;
                }
            }

            emitter.emitExecutionComplete(executionId);

        } catch (Exception e) {
            log.error("Workflow execution failed", e);
            emitter.emitExecutionError(e.getMessage());
        }
    }

    /**
     * Topological sort of nodes based on edges
     */
    private List<ExecutionRequest.NodeDTO> topologicalSort(
            List<ExecutionRequest.NodeDTO> nodes, List<ExecutionRequest.EdgeDTO> edges) {

        Map<String, ExecutionRequest.NodeDTO> nodeMap = new LinkedHashMap<>();
        for (ExecutionRequest.NodeDTO node : nodes) {
            nodeMap.put(node.getId(), node);
        }

        // Build adjacency list and in-degree count
        Map<String, List<String>> adjacency = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        for (ExecutionRequest.NodeDTO node : nodes) {
            adjacency.put(node.getId(), new ArrayList<>());
            inDegree.put(node.getId(), 0);
        }

        for (ExecutionRequest.EdgeDTO edge : edges) {
            adjacency.get(edge.getSource()).add(edge.getTarget());
            inDegree.merge(edge.getTarget(), 1, Integer::sum);
        }

        // Kahn's algorithm
        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<ExecutionRequest.NodeDTO> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String nodeId = queue.poll();
            ExecutionRequest.NodeDTO node = nodeMap.get(nodeId);
            if (node != null) {
                result.add(node);
            }

            for (String neighbor : adjacency.getOrDefault(nodeId, List.of())) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        if (result.size() != nodes.size()) {
            throw new IllegalArgumentException("Workflow contains a cycle");
        }

        return result;
    }
}
