package com.edupilot.dto;
import com.edupilot.entity.TaskPriority; import java.time.LocalDateTime; import jakarta.validation.constraints.NotBlank;
public record TaskRequest(@NotBlank String title,String description,TaskPriority priority,LocalDateTime deadline,Long assignedTo){}
