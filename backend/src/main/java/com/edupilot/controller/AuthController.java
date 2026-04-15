package com.edupilot.controller;

import com.edupilot.dto.ApiResponse;
import com.edupilot.dto.AuthRequest;
import com.edupilot.dto.AuthResponse;
import com.edupilot.dto.GoogleLoginRequest;
import com.edupilot.dto.RegisterRequest;
import com.edupilot.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private static final Logger log = LoggerFactory.getLogger(AuthController.class);
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
    log.info(
        "Register request received: name={}, email={}, role={}",
        request.name(),
        request.email(),
        request.role());
    AuthResponse response = authService.register(request);
    return ResponseEntity.ok(ApiResponse.success("Registration successful", response));
  }

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
    log.info("Login request received for email={}", request.email());
    AuthResponse response = authService.login(request);
    return ResponseEntity.ok(ApiResponse.success("Login successful", response));
  }

  @PostMapping("/google")
  public ResponseEntity<ApiResponse<AuthResponse>> google(@Valid @RequestBody GoogleLoginRequest request) {
    AuthResponse response = authService.googleLogin(request.email(), request.fullName());
    return ResponseEntity.ok(ApiResponse.success("Google login successful", response));
  }
}
