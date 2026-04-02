package com.knowagent.controller;

import com.knowagent.model.dto.ApiResponse;
import com.knowagent.model.dto.WorkflowDTO;
import com.knowagent.model.entity.Workflow;
import com.knowagent.service.WorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @GetMapping
    public ApiResponse<List<Workflow>> listWorkflows() {
        return ApiResponse.success(workflowService.listWorkflows());
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkflowDTO> getWorkflow(@PathVariable String id) {
        return ApiResponse.success(workflowService.getWorkflow(id));
    }

    @PostMapping
    public ApiResponse<WorkflowDTO> createWorkflow(@RequestBody WorkflowDTO dto) {
        return ApiResponse.success(workflowService.createWorkflow(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<WorkflowDTO> updateWorkflow(@PathVariable String id, @RequestBody WorkflowDTO dto) {
        return ApiResponse.success(workflowService.updateWorkflow(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteWorkflow(@PathVariable String id) {
        workflowService.deleteWorkflow(id);
        return ApiResponse.success(null);
    }
}
