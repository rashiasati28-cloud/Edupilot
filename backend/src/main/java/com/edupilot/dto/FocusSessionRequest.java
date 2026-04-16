package com.edupilot.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record FocusSessionRequest(
    @NotNull(message = "User id is required")
    Long userId,
    @NotNull(message = "Session date is required")
    LocalDate sessionDate,
    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    Integer durationMin,
    @Size(max = 255)
    String sessionName
) {}

