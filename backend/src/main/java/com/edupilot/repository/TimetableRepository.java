package com.edupilot.repository;

import com.edupilot.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableRepository extends JpaRepository<TimetableEntry, Long> {
    List<TimetableEntry> findByStudentId(Long studentId);
    void deleteByStudentIdAndDayOfWeekAndStartTime(Long studentId, java.time.DayOfWeek dayOfWeek, java.time.LocalTime startTime);
    void deleteByStudentId(Long studentId);
}
