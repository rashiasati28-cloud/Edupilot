package com.edupilot.dto;

import com.edupilot.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record TaskAssignmentRequest(
    @NotNull Long teacherId,
    @NotNull Long studentId,
    @NotBlank String title,
    String description,
    TaskPriority priority,
    LocalDateTime deadline) {}
