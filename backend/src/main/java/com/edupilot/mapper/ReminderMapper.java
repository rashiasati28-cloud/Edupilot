package com.edupilot.mapper;

import com.edupilot.dto.ReminderDTO;
import com.edupilot.entity.Reminder;
import com.edupilot.entity.User;

public final class ReminderMapper {
  private ReminderMapper() {}

  public static ReminderDTO toDto(Reminder reminder) {
    if (reminder == null) {
      return null;
    }
    User user = reminder.getUser();
    return new ReminderDTO(
        reminder.getId(),
        reminder.getTitle(),
        reminder.getDescription(),
        reminder.getReminderTime(),
        user == null ? null : user.getId(),
        user == null ? null : user.getFullName(),
        reminder.getCreatedAt());
  }
}
