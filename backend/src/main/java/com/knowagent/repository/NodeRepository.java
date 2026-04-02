package com.knowagent.repository;

import com.knowagent.model.entity.WorkflowNode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NodeRepository extends JpaRepository<WorkflowNode, String> {
    List<WorkflowNode> findByWorkflowId(String workflowId);
    void deleteByWorkflowId(String workflowId);
}
