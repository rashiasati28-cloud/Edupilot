package com.edupilot.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FocusSessionDTO(
    Long id,
    Long userId,
    String userName,
    LocalDate sessionDate,
    Integer durationMin,
    String sessionName,
    LocalDateTime createdAt
) {}

