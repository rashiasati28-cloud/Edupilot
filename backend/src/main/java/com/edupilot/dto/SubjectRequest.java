package com.edupilot.dto;

import jakarta.validation.constraints.NotBlank;

public record SubjectRequest(
    @NotBlank(message = "Subject name is required")
    String name,
    String description) {}
