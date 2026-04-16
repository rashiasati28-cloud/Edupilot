package com.edupilot.dto;

import java.time.LocalDateTime;

public record TaskDTO(
    Long id,
    String title,
    String description,
    String priority,
    LocalDateTime deadline,
    boolean completed,
    Long assignedToId,
    String assignedToName,
    Long createdById,
    String createdByName) {}
