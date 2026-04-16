package com.edupilot.mapper;

import com.edupilot.dto.NoteDTO;
import com.edupilot.entity.Note;
import com.edupilot.entity.User;

public final class NoteMapper {
  private NoteMapper() {}

  public static NoteDTO toDto(Note note) {
    if (note == null) {
      return null;
    }
    User user = note.getUser();
    return new NoteDTO(
        note.getId(),
        note.getTitle(),
        note.getContent(),
        user == null ? null : user.getId(),
        user == null ? null : user.getFullName(),
        note.getCreatedAt());
  }
}
