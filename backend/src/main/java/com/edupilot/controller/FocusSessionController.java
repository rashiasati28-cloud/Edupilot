package com.edupilot.controller;

import com.edupilot.dto.FocusSessionDTO;
import com.edupilot.dto.FocusSessionRequest;
import com.edupilot.entity.User;
import com.edupilot.repository.UserRepository;
import com.edupilot.service.FocusSessionService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/focus-time")
@CrossOrigin
public class FocusSessionController {
  private final FocusSessionService focusSessionService;
  private final UserRepository userRepository;

  public FocusSessionController(FocusSessionService focusSessionService, UserRepository userRepository) {
    this.focusSessionService = focusSessionService;
    this.userRepository = userRepository;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
  public ResponseEntity<FocusSessionDTO> create(@Valid @RequestBody FocusSessionRequest request, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(request.userId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
    }
    return ResponseEntity.status(HttpStatus.CREATED).body(focusSessionService.create(request));
  }

  @GetMapping("/user/{userId}")
  public ResponseEntity<List<FocusSessionDTO>> getAllForUser(@PathVariable Long userId, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
    }
    return ResponseEntity.ok(focusSessionService.getAllForUser(userId));
  }

  @GetMapping("/today/{userId}")
  public ResponseEntity<Integer> getTodayMinutes(@PathVariable Long userId, Principal principal) {
    User user = authenticatedUser(principal);
    if (!user.getId().equals(userId)) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
    }
    return ResponseEntity.ok(focusSessionService.getTodayMinutes(userId, LocalDate.now()));
  }

  private User authenticatedUser(Principal principal) {
    return userRepository
        .findByEmail(principal.getName())
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
  }
}

