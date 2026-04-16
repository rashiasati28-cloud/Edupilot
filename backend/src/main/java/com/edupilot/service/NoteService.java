package com.edupilot.service;

import com.edupilot.dto.NoteDTO;
import com.edupilot.dto.NoteRequest;
import com.edupilot.entity.Note;
import com.edupilot.mapper.NoteMapper;
import com.edupilot.repository.NoteRepository;
import com.edupilot.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class NoteService {
  private final NoteRepository noteRepository;
  private final UserRepository userRepository;

  public NoteService(NoteRepository noteRepository, UserRepository userRepository) {
    this.noteRepository = noteRepository;
    this.userRepository = userRepository;
  }

  @Transactional(readOnly = true)
  public List<NoteDTO> getByUser(Long userId) {
    validateUserExists(userId);
    return noteRepository.findByUserId(userId).stream().map(NoteMapper::toDto).toList();
  }

  @Transactional
  public NoteDTO create(Long userId, NoteRequest request) {
    Note note = new Note();
    note.setTitle(request.title().trim());
    note.setContent(request.content().trim());
    note.setUser(
        userRepository
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    return NoteMapper.toDto(noteRepository.save(note));
  }

  @Transactional
  public void deleteNote(Long noteId) {
    if (!noteRepository.existsById(noteId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Note not found");
    }
    noteRepository.deleteById(noteId);
  }

  private void validateUserExists(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }
  }
}
