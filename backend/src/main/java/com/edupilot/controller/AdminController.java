package com.edupilot.controller;

import com.edupilot.dto.SubjectDTO;
import com.edupilot.dto.SubjectRequest;
import com.edupilot.dto.UserDTO;
import com.edupilot.mapper.UserMapper;
import com.edupilot.repository.UserRepository;
import com.edupilot.service.SubjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserRepository userRepository;
    private final SubjectService subjectService;

    public AdminController(UserRepository userRepository, SubjectService subjectService) {
        this.userRepository = userRepository;
        this.subjectService = subjectService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> users() {
        return ResponseEntity.ok(userRepository.findAll().stream().map(UserMapper::toDto).toList());
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectDTO>> listSubjects() {
        return ResponseEntity.ok(subjectService.listAll());
    }

    @PostMapping("/subjects")
    public ResponseEntity<SubjectDTO> createSubject(@Valid @RequestBody SubjectRequest request) {
        return ResponseEntity.ok(subjectService.create(request));
    }
}
