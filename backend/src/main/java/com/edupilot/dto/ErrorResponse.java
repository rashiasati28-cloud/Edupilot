package com.edupilot.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
    boolean success,
    int status,
    String error,
    String message,
    String path,
    LocalDateTime timestamp) {}
