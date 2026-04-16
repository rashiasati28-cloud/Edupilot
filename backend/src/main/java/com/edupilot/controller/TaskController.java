package com.edupilot.controller;

import com.edupilot.dto.ApiResponse;
import com.edupilot.dto.TaskDTO;
import com.edupilot.dto.TaskAssignmentRequest;
import com.edupilot.dto.TaskRequest;
import com.edupilot.entity.RoleType;
import com.edupilot.entity.Task;
import com.edupilot.entity.User;
import com.edupilot.repository.UserRepository;
import com.edupilot.service.CalendarService;
import com.edupilot.service.TaskService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin
public class TaskController {
  private final TaskService taskService;
  private final CalendarService calendarService;
  private final UserRepository userRepository;

  public TaskController(
      TaskService taskService, CalendarService calendarService, UserRepository userRepository) {
    this.taskService = taskService;
    this.calendarService = calendarService;
    this.userRepository = userRepository;
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<TaskDTO>> getByUser(@PathVariable Long userId, Principal principal) {
    User user = authenticatedUser(principal);
    if (user.getRole() == RoleType.STUDENT && !user.getId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Students can only view their own tasks");
    }
    return ResponseEntity.ok(taskService.getUserTaskResponses(userId));
  }

  @PostMapping("/creator/{creatorId}")
  @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
  public ResponseEntity<TaskDTO> create(
      @PathVariable Long creatorId, @Valid @RequestBody TaskRequest request, Principal principal) {
    User user = authenticatedUser(principal);
    if (user.getRole() == RoleType.TEACHER && !user.getId().equals(creatorId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your teacher id");
    }
    return ResponseEntity.ok(taskService.createTask(request, creatorId));
  }

  @PostMapping("/user/{userId}/self")
  public ResponseEntity<TaskDTO> createSelf(
      @PathVariable Long userId, @Valid @RequestBody TaskRequest request, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
    }
    return ResponseEntity.ok(taskService.createSelfTask(userId, request));
  }

  @PostMapping("/assign")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<ApiResponse<TaskDTO>> assignTask(
      @Valid @RequestBody TaskAssignmentRequest request, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(request.teacherId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your teacher id");
    }
    TaskDTO response =
        taskService.assignTaskToStudent(request.teacherId(), request.studentId(), request);
    return ResponseEntity.ok(ApiResponse.success("Task assigned successfully", response));
  }

  @GetMapping("/student/{studentId}")
  public ResponseEntity<ApiResponse<List<TaskDTO>>> getTasksForStudent(
      @PathVariable Long studentId, Principal principal) {
    User user = authenticatedUser(principal);
    if (user.getRole() == RoleType.STUDENT) {
      if (!user.getId().equals(studentId)) {
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "Students can only view their own tasks");
      }
      return ResponseEntity.ok(
          ApiResponse.success("Student tasks fetched successfully", taskService.getTasksForStudent(studentId)));
    }
    if (user.getRole() == RoleType.TEACHER) {
      if (!taskService.isTaskVisibleToTeacher(user.getId(), studentId)) {
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN, "Teacher is not linked to this student");
      }
      return ResponseEntity.ok(
          ApiResponse.success("Student tasks fetched successfully", taskService.getTasksForStudent(studentId)));
    }
    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
  }

  @GetMapping("/teacher/{teacherId}")
  @PreAuthorize("hasRole('TEACHER')")
  public ResponseEntity<List<TaskDTO>> getTasksForTeacher(
      @PathVariable Long teacherId, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(teacherId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your teacher id");
    }
    return ResponseEntity.ok(taskService.getTasksCreatedByTeacher(teacherId));
  }

  @PutMapping("/{taskId}")
  public ResponseEntity<TaskDTO> update(
      @PathVariable Long taskId, @Valid @RequestBody TaskRequest request) {
    return ResponseEntity.ok(taskService.updateTask(taskId, request));
  }

  @PatchMapping("/{taskId}/complete")
  public ResponseEntity<TaskDTO> complete(@PathVariable Long taskId, @RequestParam boolean value) {
    return ResponseEntity.ok(taskService.markCompleted(taskId, value));
  }

  @DeleteMapping("/{taskId}")
  public ResponseEntity<Void> delete(@PathVariable Long taskId) {
    taskService.deleteTask(taskId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{taskId}/sync-google")
  public ResponseEntity<String> syncGoogle(
      @PathVariable Long taskId, @RequestHeader("X-Google-Token") String token) {
    Task task = taskService.findTaskById(taskId);
    return calendarService.syncTaskToGoogle(token, task);
  }

  private User authenticatedUser(Principal principal) {
    return userRepository
        .findByEmail(principal.getName())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
  }
}
