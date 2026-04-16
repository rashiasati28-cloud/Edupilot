package com.edupilot.dto;

import com.edupilot.entity.RoleType;
import java.time.LocalDateTime;
import java.util.Set;

public record UserDTO(
    Long id,
    String fullName,
    String email,
    RoleType role,
    boolean enabled,
    LocalDateTime createdAt,
    Set<String> roles) {}
