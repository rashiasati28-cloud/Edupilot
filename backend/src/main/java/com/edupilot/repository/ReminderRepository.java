package com.edupilot.repository;

import com.edupilot.entity.Reminder;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
  @EntityGraph(attributePaths = "user")
  List<Reminder> findByUserIdOrderByReminderTimeAsc(Long userId);

  @EntityGraph(attributePaths = "user")
  List<Reminder> findByUserIdAndReminderTimeAfterOrderByReminderTimeAsc(Long userId, LocalDateTime now);

  boolean existsByUserIdAndTitleIgnoreCaseAndReminderTime(Long userId, String title, LocalDateTime reminderTime);

  @Override
  @EntityGraph(attributePaths = "user")
  Optional<Reminder> findById(Long id);
}
