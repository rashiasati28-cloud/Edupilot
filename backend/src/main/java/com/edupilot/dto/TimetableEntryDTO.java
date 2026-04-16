package com.edupilot.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimetableEntryDTO(
    Long id,
    DayOfWeek dayOfWeek,
    String subject,
    LocalTime startTime,
    LocalTime endTime,
    Long teacherId,
    String teacherName,
    Long studentId,
    String studentName,
    String color) {}
