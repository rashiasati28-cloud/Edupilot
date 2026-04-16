package com.edupilot.service;

import com.edupilot.dto.TeacherStudentSummaryResponse;
import com.edupilot.entity.RoleType;
import com.edupilot.entity.TeacherStudent;
import com.edupilot.entity.User;
import com.edupilot.repository.TeacherStudentRepository;
import com.edupilot.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TeacherService {
  private final TeacherStudentRepository teacherStudentRepository;
  private final UserRepository userRepository;

  public TeacherService(
      TeacherStudentRepository teacherStudentRepository, UserRepository userRepository) {
    this.teacherStudentRepository = teacherStudentRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public TeacherStudentSummaryResponse assignStudentToTeacher(Long teacherId, Long studentId) {
    User teacher = getTeacher(teacherId);
    User student = getStudent(studentId);

    teacherStudentRepository
        .findByTeacherIdAndStudentId(teacherId, studentId)
        .ifPresent(
            relation -> {
              throw new ResponseStatusException(
                  HttpStatus.CONFLICT, "Student is already assigned to this teacher");
            });

    TeacherStudent relation = new TeacherStudent();
    relation.setTeacher(teacher);
    relation.setStudent(student);
    teacherStudentRepository.save(relation);
    return toSummary(student);
  }

  @Transactional(readOnly = true)
  public List<TeacherStudentSummaryResponse> getStudentsByTeacher(Long teacherId) {
    getTeacher(teacherId);
    return teacherStudentRepository.findByTeacherId(teacherId).stream()
        .map(TeacherStudent::getStudent)
        .map(this::toSummary)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<TeacherStudentSummaryResponse> getTeachersByStudent(Long studentId) {
    getStudent(studentId);
    return teacherStudentRepository.findByStudentId(studentId).stream()
        .map(TeacherStudent::getTeacher)
        .map(this::toSummary)
        .toList();
  }

  @Transactional(readOnly = true)
  public boolean isTeacherAssignedToStudent(Long teacherId, Long studentId) {
    return teacherStudentRepository.findByTeacherIdAndStudentId(teacherId, studentId).isPresent();
  }

  @Transactional(readOnly = true)
  public void validateTeacherStudentRelationship(Long teacherId, Long studentId) {
    getTeacher(teacherId);
    getStudent(studentId);
    if (!isTeacherAssignedToStudent(teacherId, studentId)) {
      throw new ResponseStatusException(
          HttpStatus.FORBIDDEN, "Teacher is not linked to this student");
    }
  }

  private User getTeacher(Long teacherId) {
    User teacher =
        userRepository
            .findById(teacherId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher not found"));
    if (teacher.getRole() != RoleType.TEACHER) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a teacher");
    }
    return teacher;
  }

  private User getStudent(Long studentId) {
    User student =
        userRepository
            .findById(studentId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
    if (student.getRole() != RoleType.STUDENT) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a student");
    }
    return student;
  }

  private TeacherStudentSummaryResponse toSummary(User user) {
    return new TeacherStudentSummaryResponse(
        user.getId(), user.getFullName(), user.getEmail(), user.getRole().name());
  }
}
