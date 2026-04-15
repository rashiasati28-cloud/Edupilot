package com.edupilot.service;
import com.edupilot.dto.NoteRequest; import com.edupilot.entity.*; import com.edupilot.repository.*; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.web.server.ResponseStatusException; import java.util.List;
@Service public class NoteService{
  private final NoteRepository noteRepository; private final UserRepository userRepository;
  public NoteService(NoteRepository noteRepository,UserRepository userRepository){this.noteRepository=noteRepository;this.userRepository=userRepository;}
  public List<Note> getByUser(Long userId){return noteRepository.findByUserId(userId);}
  public Note create(Long userId, NoteRequest request){Note n=new Note(); n.setTitle(request.title());n.setContent(request.content());n.setUser(userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"))); return noteRepository.save(n);}
  public void deleteNote(Long noteId){noteRepository.deleteById(noteId);}
}
