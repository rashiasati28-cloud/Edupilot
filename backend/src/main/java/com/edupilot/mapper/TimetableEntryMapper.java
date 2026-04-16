package com.edupilot.mapper;

import com.edupilot.dto.TimetableEntryDTO;
import com.edupilot.entity.TimetableEntry;
import com.edupilot.entity.User;

public final class TimetableEntryMapper {
  private TimetableEntryMapper() {}

  public static TimetableEntryDTO toDto(TimetableEntry entry) {
    if (entry == null) {
      return null;
    }
    User teacher = entry.getTeacher();
    User student = entry.getStudent();
    return new TimetableEntryDTO(
        entry.getId(),
        entry.getDayOfWeek(),
        entry.getSubject(),
        entry.getStartTime(),
        entry.getEndTime(),
        teacher == null ? null : teacher.getId(),
        teacher == null ? null : teacher.getFullName(),
        student == null ? null : student.getId(),
        student == null ? null : student.getFullName(),
        entry.getColor());
  }
}
