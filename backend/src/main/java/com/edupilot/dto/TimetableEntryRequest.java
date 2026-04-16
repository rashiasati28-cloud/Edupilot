package com.edupilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimetableEntryRequest(
    @NotNull(message = "Day of week is required")
    DayOfWeek dayOfWeek,
    @NotBlank(message = "Subject is required")
    String subject,
    @NotNull(message = "Start time is required")
    LocalTime startTime,
    @NotNull(message = "End time is required")
    LocalTime endTime,
    Long teacherId,
    Long studentId,
    @Size(max = 512)
    String color) {}
