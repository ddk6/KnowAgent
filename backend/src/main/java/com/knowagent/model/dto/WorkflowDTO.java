package com.knowagent.model.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class WorkflowDTO {
    private String id;
    private String name;
    private String description;
    private Integer status;
    private Integer version;
    private List<NodeDTO> nodes;
    private List<EdgeDTO> edges;
    private String createdAt;
    private String updatedAt;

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
        private String sourceHandle;
        private String targetHandle;
    }
}
