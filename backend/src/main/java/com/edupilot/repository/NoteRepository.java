package com.edupilot.repository;

import com.edupilot.entity.Note;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {
  @EntityGraph(attributePaths = "user")
  List<Note> findByUserId(Long userId);

  @Override
  @EntityGraph(attributePaths = "user")
  Optional<Note> findById(Long id);
}
