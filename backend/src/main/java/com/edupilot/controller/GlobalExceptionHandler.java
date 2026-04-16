package com.edupilot.controller;

import com.edupilot.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import java.time.LocalDateTime;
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
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    String message =
        ex.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
    log.warn("Validation failed for {} {}: {}", request.getMethod(), request.getRequestURI(), message);
    return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleResponseStatus(
      ResponseStatusException ex, HttpServletRequest request) {
    HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
    if (status == null) {
      status = HttpStatus.INTERNAL_SERVER_ERROR;
    }
    log.warn(
        "Request failed for {} {} with status {}: {}",
        request.getMethod(),
        request.getRequestURI(),
        ex.getStatusCode(),
        ex.getReason());
    return buildErrorResponse(status, ex.getReason(), request);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(
      ConstraintViolationException ex, HttpServletRequest request) {
    String message =
        ex.getConstraintViolations().stream()
            .map(violation -> violation.getMessage())
            .collect(Collectors.joining(", "));
    log.warn("Constraint violation for {} {}: {}", request.getMethod(), request.getRequestURI(), message);
    return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponse> handleValidationException(
      ValidationException ex, HttpServletRequest request) {
    log.warn("Validation exception for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
    return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleUnreadableBody(
      HttpMessageNotReadableException ex, HttpServletRequest request) {
    log.error("Unreadable request body for {} {}", request.getMethod(), request.getRequestURI(), ex);
    return buildErrorResponse(
        HttpStatus.BAD_REQUEST, "Invalid JSON payload. Check field values and types.", request);
  }

  @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
  public ResponseEntity<ErrorResponse> handleBadArguments(
      Exception ex, HttpServletRequest request) {
    log.warn("Bad request data for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
    return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request parameter or enum value.", request);
  }

  @ExceptionHandler(NoSuchElementException.class)
  public ResponseEntity<ErrorResponse> handleNoSuchElement(
      NoSuchElementException ex, HttpServletRequest request) {
    log.warn("Missing resource for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
    String message = ex.getMessage() == null || ex.getMessage().isBlank() ? "Requested resource was not found." : ex.getMessage();
    return buildErrorResponse(HttpStatus.NOT_FOUND, message, request);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleDataIntegrity(
      DataIntegrityViolationException ex, HttpServletRequest request) {
    log.error("Data integrity violation for {} {}", request.getMethod(), request.getRequestURI(), ex);
    return buildErrorResponse(
        HttpStatus.CONFLICT,
        "Request conflicts with existing data or database constraints.",
        request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
    log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);
    String message = ex.getMessage();
    if (message == null || message.isBlank()) {
      message = "Unexpected server error. Please check server logs.";
    } else {
      message = "Unexpected server error: " + message;
    }
    return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, message, request);
  }

  private ResponseEntity<ErrorResponse> buildErrorResponse(
      HttpStatus status, String message, HttpServletRequest request) {
    return ResponseEntity.status(status)
        .body(
            new ErrorResponse(
                false,
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                LocalDateTime.now()));
  }
}
