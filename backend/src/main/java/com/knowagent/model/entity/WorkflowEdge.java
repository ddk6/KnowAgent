package com.knowagent.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workflow_edge")
public class WorkflowEdge {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "workflow_id", nullable = false, length = 36)
    private String workflowId;

    @Column(name = "source_node_id", nullable = false, length = 36)
    private String sourceNodeId;

    @Column(name = "target_node_id", nullable = false, length = 36)
    private String targetNodeId;

    @Column(length = 50)
    private String sourceHandle;

    @Column(length = 50)
    private String targetHandle;

    @Column(columnDefinition = "TEXT")
    private String conditionExpr;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
