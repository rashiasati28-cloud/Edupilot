package com.edupilot.service;

import com.edupilot.entity.TimetableEntry;
import com.edupilot.repository.TimetableRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
public class TimetableService {
    private final TimetableRepository timetableRepository;

    public TimetableService(TimetableRepository timetableRepository) {
        this.timetableRepository = timetableRepository;
    }

    public List<TimetableEntry> getStudentTimetable(Long studentId) {
        return timetableRepository.findByStudentId(studentId);
    }

    public TimetableEntry create(TimetableEntry entry) {
        return timetableRepository.save(entry);
    }

    public void deleteStudentSlot(Long studentId, String dayOfWeek, String startTime) {
        timetableRepository.deleteByStudentIdAndDayOfWeekAndStartTime(
                studentId,
                DayOfWeek.valueOf(dayOfWeek.toUpperCase()),
                LocalTime.parse(startTime.length() == 5 ? startTime + ":00" : startTime)
        );
    }

    public void clearStudentTimetable(Long studentId) {
        timetableRepository.deleteByStudentId(studentId);
    }
}
