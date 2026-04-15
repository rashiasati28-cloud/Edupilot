package com.edupilot.controller;

import com.edupilot.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ValidationException;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    String message =
        ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
    log.warn("Validation failed for {} {}: {}", request.getMethod(), request.getRequestURI(), message);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.failure(message));
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ApiResponse<Void>> handleResponseStatus(
      ResponseStatusException ex, HttpServletRequest request) {
    log.warn(
        "Request failed for {} {} with status {}: {}",
        request.getMethod(),
        request.getRequestURI(),
        ex.getStatusCode(),
        ex.getReason());
    return ResponseEntity.status(ex.getStatusCode()).body(ApiResponse.failure(ex.getReason()));
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ApiResponse<Void>> handleValidationException(
      ValidationException ex, HttpServletRequest request) {
    log.warn("Validation exception for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.failure(ex.getMessage()));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(
      HttpMessageNotReadableException ex, HttpServletRequest request) {
    log.error("Unreadable request body for {} {}", request.getMethod(), request.getRequestURI(), ex);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.failure("Invalid JSON payload. Check field values and types."));
  }

  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<ApiResponse<Void>> handleNoSuchElement(
      NoSuchElementException ex, HttpServletRequest request) {
    log.warn("Missing resource for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
    String message = ex.getMessage() == null || ex.getMessage().isBlank() ? "Requested resource was not found." : ex.getMessage();
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.failure(message));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(
      DataIntegrityViolationException ex, HttpServletRequest request) {
    log.error("Data integrity violation for {} {}", request.getMethod(), request.getRequestURI(), ex);
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ApiResponse.failure("Request conflicts with existing data or database constraints."));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex, HttpServletRequest request) {
    log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);
    String message = ex.getMessage();
    if (message == null || message.isBlank()) {
      message = "Unexpected server error. Please check server logs.";
    } else {
      message = "Unexpected server error: " + message;
    }
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.failure(message));
  }
}
