package com.edupilot.controller;

import com.edupilot.dto.ReminderRequest;
import com.edupilot.dto.ReminderResponse;
import com.edupilot.service.ReminderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reminders")
@CrossOrigin
public class ReminderController {
  private final ReminderService reminderService;

  public ReminderController(ReminderService reminderService) {
    this.reminderService = reminderService;
  }

  @PostMapping
  public ResponseEntity<ReminderResponse> create(@Valid @RequestBody ReminderRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(reminderService.create(request));
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<ReminderResponse>> getByUser(@PathVariable Long userId) {
    return ResponseEntity.ok(reminderService.getByUserId(userId));
  }

  @GetMapping("/upcoming/{userId}")
  public ResponseEntity<List<ReminderResponse>> getUpcoming(@PathVariable Long userId) {
    return ResponseEntity.ok(reminderService.getUpcomingByUserId(userId));
  }

  @DeleteMapping("/{reminderId}")
  public ResponseEntity<Void> delete(@PathVariable Long reminderId) {
    reminderService.delete(reminderId);
    return ResponseEntity.noContent().build();
  }
}
