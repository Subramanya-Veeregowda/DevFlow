package com.devflow.service;

import com.devflow.dto.TaskDto;
import com.devflow.dto.WorkflowDto;
import com.devflow.entity.Task;
import com.devflow.entity.TaskStatus;
import com.devflow.entity.Workflow;
import com.devflow.exception.ResourceNotFoundException;
import com.devflow.repository.TaskRepository;
import com.devflow.repository.WorkflowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final TaskRepository taskRepository;

    @Transactional
    public WorkflowDto createWorkflow(WorkflowDto dto) {
        Workflow workflow = Workflow.builder()
                .name(dto.getName())
                .apiKey(UUID.randomUUID().toString()) // Generate API key automatically
                .build();
        
        workflow = workflowRepository.save(workflow);

        if (dto.getTasks() != null) {
            for (int i = 0; i < dto.getTasks().size(); i++) {
                Task task = Task.builder()
                        .workflow(workflow)
                        .stepOrder(i + 1)
                        .status(TaskStatus.PENDING)
                        .build();
                taskRepository.save(task);
            }
        }

        return mapToDto(workflow);
    }

    public WorkflowDto getWorkflow(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with ID: " + id));
        return mapToDto(workflow);
    }

    @Transactional
    public void executeWorkflow(Long workflowId) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with ID: " + workflowId));

        List<Task> tasks = taskRepository.findByWorkflowIdOrderByStepOrderAsc(workflowId);
        
        for (Task task : tasks) {
            try {
                task.setStatus(TaskStatus.RUNNING);
                taskRepository.save(task);
                
                // Simulate task execution
                Thread.sleep(1000); 
                
                task.setStatus(TaskStatus.COMPLETED);
                taskRepository.save(task);
            } catch (Exception e) {
                task.setStatus(TaskStatus.FAILED);
                taskRepository.save(task);
                throw new RuntimeException("Workflow execution failed at task: " + task.getId(), e);
            }
        }
    }

    private WorkflowDto mapToDto(Workflow workflow) {
        List<Task> tasks = taskRepository.findByWorkflowIdOrderByStepOrderAsc(workflow.getId());
        List<TaskDto> taskDtos = tasks.stream()
                .map(t -> TaskDto.builder()
                        .id(t.getId())
                        .stepOrder(t.getStepOrder())
                        .status(t.getStatus())
                        .build())
                .collect(Collectors.toList());

        return WorkflowDto.builder()
                .id(workflow.getId())
                .name(workflow.getName())
                .apiKey(workflow.getApiKey())
                .tasks(taskDtos)
                .build();
    }
}
