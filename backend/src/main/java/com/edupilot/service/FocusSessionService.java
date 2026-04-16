package com.edupilot.service;

import com.edupilot.dto.FocusSessionDTO;
import com.edupilot.dto.FocusSessionRequest;
import com.edupilot.entity.FocusSession;
import com.edupilot.entity.User;
import com.edupilot.mapper.FocusSessionMapper;
import com.edupilot.repository.FocusSessionRepository;
import com.edupilot.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FocusSessionService {
  private final FocusSessionRepository focusSessionRepository;
  private final UserRepository userRepository;

  public FocusSessionService(FocusSessionRepository focusSessionRepository, UserRepository userRepository) {
    this.focusSessionRepository = focusSessionRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public FocusSessionDTO create(FocusSessionRequest request) {
    User user =
        userRepository
            .findById(request.userId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    FocusSession s = new FocusSession();
    s.setUser(user);
    s.setSessionDate(request.sessionDate());
    s.setDurationMin(request.durationMin());
    s.setSessionName(request.sessionName() == null ? null : request.sessionName().trim());
    return FocusSessionMapper.toDto(focusSessionRepository.save(s));
  }

  @Transactional(readOnly = true)
  public List<FocusSessionDTO> getAllForUser(Long userId) {
    ensureUserExists(userId);
    return focusSessionRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
        .map(FocusSessionMapper::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public int getTodayMinutes(Long userId, LocalDate today) {
    ensureUserExists(userId);
    return focusSessionRepository.findByUserIdAndSessionDate(userId, today).stream()
        .mapToInt(FocusSession::getDurationMin)
        .sum();
  }

  private void ensureUserExists(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }
  }
}

