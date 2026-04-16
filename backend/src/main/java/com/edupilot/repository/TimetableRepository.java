package com.edupilot.repository;

import com.edupilot.entity.TimetableEntry;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {
    @EntityGraph(attributePaths = {"teacher", "student"})
    List<TimetableEntry> findByStudentId(Long studentId);
    void deleteByStudentIdAndDayOfWeekAndStartTime(Long studentId, DayOfWeek dayOfWeek, LocalTime startTime);
    void deleteByStudentId(Long studentId);

    @Override
    @EntityGraph(attributePaths = {"teacher", "student"})
    Optional<TimetableEntry> findById(Long id);
}
