package com.edupilot.controller;

import com.edupilot.dto.TimetableEntryDTO;
import com.edupilot.dto.TimetableEntryRequest;
import com.edupilot.repository.UserRepository;
import com.edupilot.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/timetable")
@CrossOrigin
public class TimetableController {
    private final TimetableService timetableService;
    private final UserRepository userRepository;

    public TimetableController(TimetableService timetableService, UserRepository userRepository) {
        this.timetableService = timetableService;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<TimetableEntryDTO>> getStudentTimetable(@PathVariable Long studentId) {
        return ResponseEntity.ok(timetableService.getStudentTimetable(studentId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<TimetableEntryDTO> create(@Valid @RequestBody TimetableEntryRequest request) {
        return ResponseEntity.ok(timetableService.create(request));
    }

    @PostMapping("/student/{studentId}/self")
    public ResponseEntity<TimetableEntryDTO> createForStudent(
            @PathVariable Long studentId,
            @Valid @RequestBody TimetableEntryRequest request,
            Principal principal
    ) {
        var user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
        if (!user.getId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
        }
        return ResponseEntity.ok(timetableService.createForStudent(studentId, request));
    }

    @DeleteMapping("/student/{studentId}/slot")
    public ResponseEntity<Void> deleteStudentSlot(
            @PathVariable Long studentId,
            @RequestParam String dayOfWeek,
            @RequestParam String startTime,
            Principal principal
    ) {
        var user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
        if (!user.getId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
        }
        timetableService.deleteStudentSlot(studentId, dayOfWeek, startTime);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/student/{studentId}")
    public ResponseEntity<Void> clearStudentTimetable(@PathVariable Long studentId, Principal principal) {
        var user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Authenticated user not found"));
        if (!user.getId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your user id");
        }
        timetableService.clearStudentTimetable(studentId);
        return ResponseEntity.noContent().build();
    }
}
