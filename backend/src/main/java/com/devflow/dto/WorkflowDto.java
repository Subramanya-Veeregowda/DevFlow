package com.devflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkflowDto {
    private Long id;
    
    @NotBlank(message = "Workflow name is required")
    private String name;
    
    private String apiKey;
    
    private List<TaskDto> tasks;
}
