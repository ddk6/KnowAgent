package com.knowagent.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workflow_execution")
public class WorkflowExecution {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "workflow_id", nullable = false, length = 36)
    private String workflowId;

    @Column(nullable = false, length = 20)
    private String status; // RUNNING, COMPLETED, FAILED, CANCELLED

    @Column(columnDefinition = "TEXT")
    private String inputData; // JSON

    @Column(columnDefinition = "TEXT")
    private String outputData; // JSON

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    private Long totalDuration; // milliseconds

    @CreationTimestamp
    private LocalDateTime startedAt;

    private LocalDateTime finishedAt;
}
