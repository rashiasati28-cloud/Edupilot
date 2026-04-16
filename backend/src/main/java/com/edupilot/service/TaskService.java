package com.edupilot.service;

import com.edupilot.dto.TaskAssignmentRequest;
import com.edupilot.dto.TaskDTO;
import com.edupilot.dto.TaskRequest;
import com.edupilot.entity.RoleType;
import com.edupilot.entity.Task;
import com.edupilot.entity.TaskPriority;
import com.edupilot.entity.User;
import com.edupilot.mapper.TaskMapper;
import com.edupilot.repository.TaskRepository;
import com.edupilot.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
  private final TaskRepository taskRepository;
  private final UserRepository userRepository;
  private final TeacherService teacherService;

  public TaskService(
      TaskRepository taskRepository, UserRepository userRepository, TeacherService teacherService) {
    this.taskRepository = taskRepository;
    this.userRepository = userRepository;
    this.teacherService = teacherService;
  }

  @Transactional(readOnly = true)
  public List<Task> getUserTasks(Long userId) {
    return taskRepository.findByAssignedToId(userId);
  }

  @Transactional(readOnly = true)
  public List<TaskDTO> getUserTaskResponses(Long userId) {
    return taskRepository.findByAssignedToId(userId).stream().map(TaskMapper::toDto).toList();
  }

  @Transactional
  public TaskDTO createTask(TaskRequest request, Long creatorId) {
    if (request.assignedTo() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assigned user is required");
    }
    Task task = buildTask(request.title(), request.description(), request.priority(), request.deadline());
    task.setCreatedBy(findUser(creatorId, "Creator user not found"));
    task.setAssignedTo(findUser(request.assignedTo(), "Assigned user not found"));
    return TaskMapper.toDto(taskRepository.save(task));
  }

  @Transactional
  public TaskDTO createSelfTask(Long userId, TaskRequest request) {
    User user = findUser(userId, "User not found");
    Task task = buildTask(request.title(), request.description(), request.priority(), request.deadline());
    task.setAssignedTo(user);
    task.setCreatedBy(user);
    return TaskMapper.toDto(taskRepository.save(task));
  }

  @Transactional
  public TaskDTO assignTaskToStudent(Long teacherId, Long studentId, TaskAssignmentRequest request) {
    User teacher = findUser(teacherId, "Teacher not found");
    User student = findUser(studentId, "Student not found");
    if (teacher.getRole() != RoleType.TEACHER) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a teacher");
    }
    if (student.getRole() != RoleType.STUDENT) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a student");
    }
    teacherService.validateTeacherStudentRelationship(teacherId, studentId);

    Task task =
        buildTask(request.title(), request.description(), request.priority(), request.deadline());
    task.setCreatedBy(teacher);
    task.setAssignedTo(student);
    return TaskMapper.toDto(taskRepository.save(task));
  }

  @Transactional(readOnly = true)
  public List<TaskDTO> getTasksForStudent(Long studentId) {
    return taskRepository.findByAssignedToId(studentId).stream().map(TaskMapper::toDto).toList();
  }

  @Transactional(readOnly = true)
  public List<TaskDTO> getTasksCreatedByTeacher(Long teacherId) {
    User teacher = findUser(teacherId, "Teacher not found");
    if (teacher.getRole() != RoleType.TEACHER && teacher.getRole() != RoleType.ADMIN) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a teacher");
    }
    return taskRepository.findByCreatedById(teacherId).stream().map(TaskMapper::toDto).toList();
  }

  @Transactional
  public TaskDTO updateTask(Long id, TaskRequest request) {
    Task task =
        taskRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    task.setTitle(request.title());
    task.setDescription(request.description());
    task.setPriority(request.priority() == null ? task.getPriority() : request.priority());
    task.setDeadline(request.deadline());
    return TaskMapper.toDto(taskRepository.save(task));
  }

  @Transactional
  public TaskDTO markCompleted(Long id, boolean value) {
    Task task =
        taskRepository
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    task.setCompleted(value);
    return TaskMapper.toDto(taskRepository.save(task));
  }

  @Transactional
  public void deleteTask(Long id) {
    taskRepository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public Task findTaskById(Long id) {
    return taskRepository
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
  }

  @Transactional(readOnly = true)
  public boolean isTaskVisibleToTeacher(Long teacherId, Long studentId) {
    return teacherService.isTeacherAssignedToStudent(teacherId, studentId);
  }

  private User findUser(Long userId, String errorMessage) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, errorMessage));
  }

  private Task buildTask(
      String title, String description, TaskPriority priority, java.time.LocalDateTime deadline) {
    Task task = new Task();
    task.setTitle(title);
    task.setDescription(description);
    task.setPriority(priority == null ? TaskPriority.MEDIUM : priority);
    task.setDeadline(deadline);
    return task;
  }
}
