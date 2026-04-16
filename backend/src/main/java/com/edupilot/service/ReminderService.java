package com.edupilot.service;

import com.edupilot.dto.ReminderDTO;
import com.edupilot.dto.ReminderRequest;
import com.edupilot.entity.Reminder;
import com.edupilot.entity.User;
import com.edupilot.mapper.ReminderMapper;
import com.edupilot.repository.ReminderRepository;
import com.edupilot.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReminderService {
  private final ReminderRepository reminderRepository;
  private final UserRepository userRepository;

  public ReminderService(ReminderRepository reminderRepository, UserRepository userRepository) {
    this.reminderRepository = reminderRepository;
    this.userRepository = userRepository;
  }

  @Transactional
  public ReminderDTO create(ReminderRequest request) {
    User user =
        userRepository
            .findById(request.userId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    String title = request.title().trim();
    if (reminderRepository.existsByUserIdAndTitleIgnoreCaseAndReminderTime(
        user.getId(), title, request.reminderTime())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Reminder already exists for this time.");
    }

    Reminder reminder = new Reminder();
    reminder.setTitle(title);
    reminder.setDescription(request.description() == null ? "" : request.description().trim());
    reminder.setReminderTime(request.reminderTime());
    reminder.setUser(user);

    return ReminderMapper.toDto(reminderRepository.save(reminder));
  }

  @Transactional(readOnly = true)
  public List<ReminderDTO> getByUserId(Long userId) {
    ensureUserExists(userId);
    return reminderRepository.findByUserIdOrderByReminderTimeAsc(userId).stream()
        .map(ReminderMapper::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<ReminderDTO> getUpcomingByUserId(Long userId) {
    ensureUserExists(userId);
    return reminderRepository
        .findByUserIdAndReminderTimeAfterOrderByReminderTimeAsc(userId, LocalDateTime.now())
        .stream()
        .map(ReminderMapper::toDto)
        .toList();
  }

  @Transactional
  public void delete(Long reminderId) {
    Reminder reminder =
        reminderRepository
            .findById(reminderId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reminder not found"));
    reminderRepository.delete(reminder);
  }

  private void ensureUserExists(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
    }
  }
}
