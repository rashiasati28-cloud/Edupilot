package com.edupilot.controller;

import com.edupilot.dto.ApiResponse;
import com.edupilot.dto.TeacherStudentSummaryResponse;
import com.edupilot.entity.RoleType;
import com.edupilot.entity.User;
import com.edupilot.repository.UserRepository;
import com.edupilot.service.TeacherService;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class TeacherController {
  private final TeacherService teacherService;
  private final UserRepository userRepository;

  public TeacherController(TeacherService teacherService, UserRepository userRepository) {
    this.teacherService = teacherService;
    this.userRepository = userRepository;
  }

  @GetMapping("/teacher/{teacherId}/students")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<ApiResponse<List<TeacherStudentSummaryResponse>>> getStudentsByTeacher(
      @PathVariable Long teacherId, Principal principal) {
    User user = authenticatedUser(principal);
    ensureUserOwnsIdAndRole(user, teacherId, RoleType.TEACHER, "teacher");
    return ResponseEntity.ok(
        ApiResponse.success("Students fetched successfully", teacherService.getStudentsByTeacher(teacherId)));
  }

  @PostMapping("/teacher/{teacherId}/assign-student/{studentId}")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<ApiResponse<TeacherStudentSummaryResponse>> assignStudentToTeacher(
      @PathVariable Long teacherId, @PathVariable Long studentId, Principal principal) {
    User user = authenticatedUser(principal);
    ensureUserOwnsIdAndRole(user, teacherId, RoleType.TEACHER, "teacher");
    return ResponseEntity.ok(
        ApiResponse.success(
            "Student assigned successfully",
            teacherService.assignStudentToTeacher(teacherId, studentId)));
  }

  @GetMapping("/student/{studentId}/teachers")
  @PreAuthorize("hasRole('STUDENT')")
  public ResponseEntity<ApiResponse<List<TeacherStudentSummaryResponse>>> getTeachersByStudent(
      @PathVariable Long studentId, Principal principal) {
    User user = authenticatedUser(principal);
    ensureUserOwnsIdAndRole(user, studentId, RoleType.STUDENT, "student");
    return ResponseEntity.ok(
        ApiResponse.success("Teachers fetched successfully", teacherService.getTeachersByStudent(studentId)));
  }

  private User authenticatedUser(Principal principal) {
    return userRepository
        .findByEmail(principal.getName())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
  }

  private void ensureUserOwnsIdAndRole(User user, Long expectedId, RoleType expectedRole, String label) {
    if (!user.getId().equals(expectedId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your " + label + " id");
    }
    if (user.getRole() != expectedRole) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
    }
  }
}
