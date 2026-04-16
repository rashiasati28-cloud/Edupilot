package com.edupilot.repository;

import com.edupilot.entity.FocusSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FocusSessionRepository extends JpaRepository<FocusSession, Long> {
  @EntityGraph(attributePaths = "user")
  List<FocusSession> findByUserIdOrderByCreatedAtDesc(Long userId);

  @EntityGraph(attributePaths = "user")
  List<FocusSession> findByUserIdAndSessionDate(Long userId, LocalDate sessionDate);
}

