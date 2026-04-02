package com.knowagent.repository;

import com.knowagent.model.entity.WorkflowEdge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EdgeRepository extends JpaRepository<WorkflowEdge, String> {
    List<WorkflowEdge> findByWorkflowId(String workflowId);
    void deleteByWorkflowId(String workflowId);
}
