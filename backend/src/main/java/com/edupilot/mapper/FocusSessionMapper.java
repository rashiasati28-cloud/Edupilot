package com.edupilot.mapper;

import com.edupilot.dto.FocusSessionDTO;
import com.edupilot.entity.FocusSession;
import com.edupilot.entity.User;

public final class FocusSessionMapper {
  private FocusSessionMapper() {}

  public static FocusSessionDTO toDto(FocusSession session) {
    if (session == null) {
      return null;
    }
    User user = session.getUser();
    return new FocusSessionDTO(
        session.getId(),
        user == null ? null : user.getId(),
        user == null ? null : user.getFullName(),
        session.getSessionDate(),
        session.getDurationMin(),
        session.getSessionName(),
        session.getCreatedAt());
  }
}

