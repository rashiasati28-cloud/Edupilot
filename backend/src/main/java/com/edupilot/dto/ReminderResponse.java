package com.edupilot.dto;

import java.time.LocalDateTime;

public record ReminderResponse(
    Long id,
    String title,
    String description,
    LocalDateTime reminderTime,
    Long userId,
    String userName,
    LocalDateTime createdAt
) {}
