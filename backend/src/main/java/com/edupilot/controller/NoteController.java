package com.edupilot.controller;

import com.edupilot.dto.NoteDTO;
import com.edupilot.dto.NoteRequest;
import com.edupilot.service.NoteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin
public class NoteController {
  private final NoteService noteService;

  public NoteController(NoteService noteService) {
    this.noteService = noteService;
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<NoteDTO>> list(@PathVariable Long userId) {
    return ResponseEntity.ok(noteService.getByUser(userId));
  }

  @PostMapping("/user/{userId}")
  public ResponseEntity<NoteDTO> create(
      @PathVariable Long userId, @Valid @RequestBody NoteRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(userId, request));
  }

  @DeleteMapping("/{noteId}")
  public ResponseEntity<Void> delete(@PathVariable Long noteId) {
    noteService.deleteNote(noteId);
    return ResponseEntity.noContent().build();
  }
}
