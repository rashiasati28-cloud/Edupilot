package com.edupilot.controller;
import com.edupilot.dto.TaskRequest; import com.edupilot.dto.TaskResponse; import com.edupilot.entity.Task; import com.edupilot.repository.UserRepository; import com.edupilot.service.*; import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.http.ResponseEntity; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException;
import java.security.Principal; import java.util.List;
@RestController @RequestMapping("/api/tasks") @CrossOrigin
public class TaskController{
  private final TaskService taskService; private final CalendarService calendarService; private final UserRepository userRepository;
  public TaskController(TaskService taskService, CalendarService calendarService, UserRepository userRepository){this.taskService=taskService;this.calendarService=calendarService;this.userRepository=userRepository;}
  @GetMapping("/user/{userId}") public ResponseEntity<List<TaskResponse>> getByUser(@PathVariable Long userId){return ResponseEntity.ok(taskService.getUserTaskResponses(userId));}
  @PostMapping("/creator/{creatorId}") @PreAuthorize("hasAnyRole('TEACHER','ADMIN')") public ResponseEntity<TaskResponse> create(@PathVariable Long creatorId,@Valid @RequestBody TaskRequest req){return ResponseEntity.ok(taskService.createTask(req,creatorId));}
  @PostMapping("/user/{userId}/self") public ResponseEntity<TaskResponse> createSelf(@PathVariable Long userId,@Valid @RequestBody TaskRequest req,Principal p){var u=userRepository.findByEmail(p.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Authenticated user not found"));if(!u.getId().equals(userId))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your user id");return ResponseEntity.ok(taskService.createSelfTask(userId,req));}
  @PutMapping("/{taskId}") public ResponseEntity<TaskResponse> update(@PathVariable Long taskId,@Valid @RequestBody TaskRequest req){return ResponseEntity.ok(taskService.updateTask(taskId,req));}
  @PatchMapping("/{taskId}/complete") public ResponseEntity<TaskResponse> complete(@PathVariable Long taskId,@RequestParam boolean value){return ResponseEntity.ok(taskService.markCompleted(taskId,value));}
  @DeleteMapping("/{taskId}") public ResponseEntity<Void> delete(@PathVariable Long taskId){taskService.deleteTask(taskId); return ResponseEntity.noContent().build();}
  @PostMapping("/{taskId}/sync-google") public ResponseEntity<String> syncGoogle(@PathVariable Long taskId,@RequestHeader("X-Google-Token") String token){Task t=taskService.findTaskById(taskId); return calendarService.syncTaskToGoogle(token,t);}
}
