package com.edupilot.controller;

import com.edupilot.dto.UserDTO;
import com.edupilot.entity.RoleType;
import com.edupilot.mapper.UserMapper;
import com.edupilot.repository.UserRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {
  private final UserRepository userRepository;

  public UserController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('STUDENT','TEACHER','ADMIN')")
  public ResponseEntity<List<UserDTO>> list(@RequestParam(required = false) RoleType role) {
    if (role != null) {
      return ResponseEntity.ok(userRepository.findByRole(role).stream().map(UserMapper::toDto).toList());
    }
    return ResponseEntity.ok(userRepository.findAll().stream().map(UserMapper::toDto).toList());
  }
}

