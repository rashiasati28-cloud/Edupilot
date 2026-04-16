package com.edupilot.dto;

import java.time.LocalDateTime;

public record NoteDTO(
    Long id,
    String title,
    String content,
    Long userId,
    String userName,
    LocalDateTime createdAt) {}
