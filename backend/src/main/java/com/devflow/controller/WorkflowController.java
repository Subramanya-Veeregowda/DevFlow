package com.devflow.controller;

import com.devflow.dto.WorkflowDto;
import com.devflow.service.WorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @PostMapping
    public ResponseEntity<WorkflowDto> createWorkflow(@Valid @RequestBody WorkflowDto workflowDto) {
        return new ResponseEntity<>(workflowService.createWorkflow(workflowDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkflowDto> getWorkflow(@PathVariable Long id) {
        return ResponseEntity.ok(workflowService.getWorkflow(id));
    }

    @PostMapping("/{id}/execute")
    public ResponseEntity<String> executeWorkflow(@PathVariable Long id) {
        workflowService.executeWorkflow(id);
        return ResponseEntity.ok("Workflow execution completed successfully.");
    }
}
