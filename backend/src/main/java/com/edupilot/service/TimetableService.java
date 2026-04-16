package com.edupilot.service;

import com.edupilot.dto.TimetableEntryDTO;
import com.edupilot.dto.TimetableEntryRequest;
import com.edupilot.entity.TimetableEntry;
import com.edupilot.entity.User;
import com.edupilot.mapper.TimetableEntryMapper;
import com.edupilot.repository.TimetableRepository;
import com.edupilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.springframework.http.HttpStatus;

@Service
public class TimetableService {
    private static final String DEFAULT_TIMETABLE_COLOR = "rgba(79,142,247,.25)|#4f8ef7";

    private final TimetableRepository timetableRepository;
    private final UserRepository userRepository;

    public TimetableService(TimetableRepository timetableRepository, UserRepository userRepository) {
        this.timetableRepository = timetableRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TimetableEntryDTO> getStudentTimetable(Long studentId) {
        validateUserExists(studentId, "Student not found");
        return timetableRepository.findByStudentId(studentId).stream().map(TimetableEntryMapper::toDto).toList();
    }

    @Transactional
    public TimetableEntryDTO create(TimetableEntryRequest request) {
        TimetableEntry entry = fromRequest(request);
        return TimetableEntryMapper.toDto(timetableRepository.save(entry));
    }

    @Transactional
    public TimetableEntryDTO createForStudent(Long studentId, TimetableEntryRequest request) {
        TimetableEntry entry = fromRequest(request);
        if (request.studentId() != null && !request.studentId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student id in payload does not match request path");
        }
        entry.setStudent(validateUserExists(studentId, "Student not found"));
        return TimetableEntryMapper.toDto(timetableRepository.save(entry));
    }

    @Transactional
    public void deleteStudentSlot(Long studentId, String dayOfWeek, String startTime) {
        validateUserExists(studentId, "Student not found");
        timetableRepository.deleteByStudentIdAndDayOfWeekAndStartTime(
                studentId,
                DayOfWeek.valueOf(dayOfWeek.toUpperCase()),
                LocalTime.parse(startTime.length() == 5 ? startTime + ":00" : startTime)
        );
    }

    @Transactional
    public void clearStudentTimetable(Long studentId) {
        validateUserExists(studentId, "Student not found");
        timetableRepository.deleteByStudentId(studentId);
    }

    private TimetableEntry fromRequest(TimetableEntryRequest request) {
        if (request.endTime().isBefore(request.startTime()) || request.endTime().equals(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        TimetableEntry entry = new TimetableEntry();
        entry.setDayOfWeek(request.dayOfWeek());
        entry.setSubject(request.subject().trim());
        entry.setStartTime(request.startTime());
        entry.setEndTime(request.endTime());
        String color = request.color();
        entry.setColor(
                color != null && !color.isBlank() ? color.trim() : DEFAULT_TIMETABLE_COLOR);
        if (request.teacherId() != null) {
            User teacher = validateUserExists(request.teacherId(), "Teacher not found");
            if (teacher.getRole() != com.edupilot.entity.RoleType.TEACHER
                && teacher.getRole() != com.edupilot.entity.RoleType.ADMIN) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Teacher id must belong to a teacher or admin user");
            }
            entry.setTeacher(teacher);
        }
        if (request.studentId() != null) {
            User student = validateUserExists(request.studentId(), "Student not found");
            if (student.getRole() != com.edupilot.entity.RoleType.STUDENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student id must belong to a student user");
            }
            entry.setStudent(student);
        }
        return entry;
    }

    private User validateUserExists(Long userId, String message) {
        return userRepository
            .findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, message));
    }
}
