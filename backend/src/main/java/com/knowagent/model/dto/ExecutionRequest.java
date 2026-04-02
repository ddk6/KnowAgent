package com.knowagent.model.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ExecutionRequest {
    private String workflowId;
    private List<NodeDTO> nodes;
    private List<EdgeDTO> edges;
    private Map<String, Object> input;

    @Data
    public static class NodeDTO {
        private String id;
        private String type;
        private String providerType;
        private String label;
        private Double positionX;
        private Double positionY;
        private Map<String, Object> config;
    }

    @Data
    public static class EdgeDTO {
        private String id;
        private String source;
        private String target;
    }
}
