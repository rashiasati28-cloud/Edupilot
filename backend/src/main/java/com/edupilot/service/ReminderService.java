package com.edupilot.service;

import com.edupilot.dto.ReminderRequest;
import com.edupilot.dto.ReminderResponse;
import com.edupilot.entity.Reminder;
import com.edupilot.entity.User;
import com.edupilot.repository.ReminderRepository;
import com.edupilot.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReminderService {
  private final ReminderRepository reminderRepository;
  private final UserRepository userRepository;

  public ReminderService(ReminderRepository reminderRepository, UserRepository userRepository) {
    this.reminderRepository = reminderRepository;
    this.userRepository = userRepository;
  }

  public ReminderResponse create(ReminderRequest request) {
    User user =
        userRepository
            .findById(request.userId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

    Reminder reminder = new Reminder();
    reminder.setTitle(request.title().trim());
    reminder.setDescription(request.description() == null ? "" : request.description().trim());
    reminder.setReminderTime(request.reminderTime());
    reminder.setUser(user);

    return toResponse(reminderRepository.save(reminder));
  }

  public List<ReminderResponse> getByUserId(Long userId) {
    ensureUserExists(userId);
    return reminderRepository.findByUserIdOrderByReminderTimeAsc(userId).stream().map(this::toResponse).toList();
  }

  public List<ReminderResponse> getUpcomingByUserId(Long userId) {
    ensureUserExists(userId);
    return reminderRepository
        .findByUserIdAndReminderTimeAfterOrderByReminderTimeAsc(userId, LocalDateTime.now())
        .stream()
        .map(this::toResponse)
        .toList();
  }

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

  private ReminderResponse toResponse(Reminder reminder) {
    User user = reminder.getUser();
    return new ReminderResponse(
        reminder.getId(),
        reminder.getTitle(),
        reminder.getDescription(),
        reminder.getReminderTime(),
        user == null ? null : user.getId(),
        user == null ? null : user.getFullName(),
        reminder.getCreatedAt());
  }
}
