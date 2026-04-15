package com.edupilot.controller;
import com.edupilot.dto.NoteRequest; import com.edupilot.entity.Note; import com.edupilot.service.NoteService; import jakarta.validation.Valid; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/notes") @CrossOrigin
public class NoteController{
  private final NoteService noteService; public NoteController(NoteService noteService){this.noteService=noteService;}
  @GetMapping("/user/{userId}") public ResponseEntity<List<Note>> list(@PathVariable Long userId){return ResponseEntity.ok(noteService.getByUser(userId));}
  @PostMapping("/user/{userId}") public ResponseEntity<Note> create(@PathVariable Long userId,@Valid @RequestBody NoteRequest request){return ResponseEntity.ok(noteService.create(userId,request));}
  @DeleteMapping("/{noteId}") public ResponseEntity<Void> delete(@PathVariable Long noteId){noteService.deleteNote(noteId);return ResponseEntity.noContent().build();}
}
