package com.edupilot.mapper;

import com.edupilot.dto.SubjectDTO;
import com.edupilot.dto.SubjectRequest;
import com.edupilot.entity.Subject;

public final class SubjectMapper {
  private SubjectMapper() {}

  public static SubjectDTO toDto(Subject subject) {
    if (subject == null) {
      return null;
    }
    return new SubjectDTO(subject.getId(), subject.getName(), subject.getDescription());
  }

  public static Subject toEntity(SubjectRequest request) {
    Subject subject = new Subject();
    subject.setName(request.name().trim());
    subject.setDescription(request.description() == null ? null : request.description().trim());
    return subject;
  }
}
