package com.knowagent.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.knowagent.model.dto.WorkflowDTO;
import com.knowagent.model.entity.Workflow;
import com.knowagent.model.entity.WorkflowEdge;
import com.knowagent.model.entity.WorkflowNode;
import com.knowagent.repository.EdgeRepository;
import com.knowagent.repository.NodeRepository;
import com.knowagent.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final NodeRepository nodeRepository;
    private final EdgeRepository edgeRepository;
    private final ObjectMapper objectMapper;

    public List<Workflow> listWorkflows() {
        return workflowRepository.findAllByOrderByUpdatedAtDesc();
    }

    public WorkflowDTO getWorkflow(String id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + id));
        List<WorkflowNode> nodes = nodeRepository.findByWorkflowId(id);
        List<WorkflowEdge> edges = edgeRepository.findByWorkflowId(id);
        return toDTO(workflow, nodes, edges);
    }

    @Transactional
    public WorkflowDTO createWorkflow(WorkflowDTO dto) {
        String workflowId = dto.getId() != null ? dto.getId() : UUID.randomUUID().toString();

        Workflow workflow = new Workflow();
        workflow.setId(workflowId);
        workflow.setName(dto.getName() != null ? dto.getName() : "Untitled");
        workflow.setDescription(dto.getDescription());
        workflow.setStatus(0);
        workflow.setVersion(1);
        workflowRepository.save(workflow);

        if (dto.getNodes() != null) {
            saveNodes(workflowId, dto.getNodes());
        }
        if (dto.getEdges() != null) {
            saveEdges(workflowId, dto.getEdges());
        }

        return getWorkflow(workflowId);
    }

    @Transactional
    public WorkflowDTO updateWorkflow(String id, WorkflowDTO dto) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workflow not found: " + id));

        if (dto.getName() != null) workflow.setName(dto.getName());
        if (dto.getDescription() != null) workflow.setDescription(dto.getDescription());
        workflowRepository.save(workflow);

        // Replace nodes and edges
        if (dto.getNodes() != null) {
            nodeRepository.deleteByWorkflowId(id);
            saveNodes(id, dto.getNodes());
        }
        if (dto.getEdges() != null) {
            edgeRepository.deleteByWorkflowId(id);
            saveEdges(id, dto.getEdges());
        }

        return getWorkflow(id);
    }

    @Transactional
    public void deleteWorkflow(String id) {
        nodeRepository.deleteByWorkflowId(id);
        edgeRepository.deleteByWorkflowId(id);
        workflowRepository.deleteById(id);
    }

    private void saveNodes(String workflowId, List<WorkflowDTO.NodeDTO> nodeDTOs) {
        for (WorkflowDTO.NodeDTO dto : nodeDTOs) {
            WorkflowNode node = new WorkflowNode();
            node.setId(dto.getId() != null ? dto.getId() : UUID.randomUUID().toString());
            node.setWorkflowId(workflowId);
            node.setType(dto.getType());
            node.setProviderType(dto.getProviderType());
            node.setLabel(dto.getLabel());
            node.setPositionX(dto.getPositionX() != null ? dto.getPositionX() : 0.0);
            node.setPositionY(dto.getPositionY() != null ? dto.getPositionY() : 0.0);
            node.setConfig(toJson(dto.getConfig()));
            nodeRepository.save(node);
        }
    }

    private void saveEdges(String workflowId, List<WorkflowDTO.EdgeDTO> edgeDTOs) {
        for (WorkflowDTO.EdgeDTO dto : edgeDTOs) {
            WorkflowEdge edge = new WorkflowEdge();
            edge.setId(dto.getId() != null ? dto.getId() : UUID.randomUUID().toString());
            edge.setWorkflowId(workflowId);
            edge.setSourceNodeId(dto.getSource());
            edge.setTargetNodeId(dto.getTarget());
            edge.setSourceHandle(dto.getSourceHandle());
            edge.setTargetHandle(dto.getTargetHandle());
            edgeRepository.save(edge);
        }
    }

    private WorkflowDTO toDTO(Workflow workflow, List<WorkflowNode> nodes, List<WorkflowEdge> edges) {
        WorkflowDTO dto = new WorkflowDTO();
        dto.setId(workflow.getId());
        dto.setName(workflow.getName());
        dto.setDescription(workflow.getDescription());
        dto.setStatus(workflow.getStatus());
        dto.setVersion(workflow.getVersion());
        dto.setCreatedAt(workflow.getCreatedAt() != null ? workflow.getCreatedAt().toString() : null);
        dto.setUpdatedAt(workflow.getUpdatedAt() != null ? workflow.getUpdatedAt().toString() : null);

        dto.setNodes(nodes.stream().map(n -> {
            WorkflowDTO.NodeDTO nodeDTO = new WorkflowDTO.NodeDTO();
            nodeDTO.setId(n.getId());
            nodeDTO.setType(n.getType());
            nodeDTO.setProviderType(n.getProviderType());
            nodeDTO.setLabel(n.getLabel());
            nodeDTO.setPositionX(n.getPositionX());
            nodeDTO.setPositionY(n.getPositionY());
            nodeDTO.setConfig(fromJson(n.getConfig()));
            return nodeDTO;
        }).toList());

        dto.setEdges(edges.stream().map(e -> {
            WorkflowDTO.EdgeDTO edgeDTO = new WorkflowDTO.EdgeDTO();
            edgeDTO.setId(e.getId());
            edgeDTO.setSource(e.getSourceNodeId());
            edgeDTO.setTarget(e.getTargetNodeId());
            edgeDTO.setSourceHandle(e.getSourceHandle());
            edgeDTO.setTargetHandle(e.getTargetHandle());
            return edgeDTO;
        }).toList());

        return dto;
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fromJson(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            return Map.of();
        }
    }
}
