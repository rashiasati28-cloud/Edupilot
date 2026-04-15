package com.edupilot.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReminderRequest(
    @NotBlank(message = "Title is required")
    String title,
    String description,
    @NotNull(message = "Reminder time is required")
    @Future(message = "Reminder time must be in the future")
    LocalDateTime reminderTime,
    @NotNull(message = "User id is required")
    Long userId
) {}
