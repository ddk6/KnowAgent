package com.knowagent.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workflow_node")
public class WorkflowNode {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "workflow_id", nullable = false, length = 36)
    private String workflowId;

    @Column(nullable = false, length = 50)
    private String type; // INPUT, LLM, AUDIO, END

    @Column(length = 50)
    private String providerType; // OPENAI, DEEPSEEK, QWEN, MINIMAX, QWEN_TTS

    @Column
    private String label;

    @Column(nullable = false)
    private Double positionX;

    @Column(nullable = false)
    private Double positionY;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String config; // JSON string for node config

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
