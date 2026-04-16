package com.edupilot.mapper;

import com.edupilot.dto.UserDTO;
import com.edupilot.entity.User;
import java.util.Set;

public final class UserMapper {
  private UserMapper() {}

  public static UserDTO toDto(User user) {
    if (user == null) {
      return null;
    }
    Set<String> roles =
        user.getRoles() == null
            ? Set.of()
            : user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    return new UserDTO(
        user.getId(),
        user.getFullName(),
        user.getEmail(),
        user.getRole(),
        user.isEnabled(),
        user.getCreatedAt(),
        roles);
  }
}
