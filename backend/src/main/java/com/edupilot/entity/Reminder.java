package com.edupilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "reminders")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Reminder {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(nullable = false)
  private LocalDateTime reminderTime;

  @Column(name = "remind_date", nullable = false)
  private LocalDate remindDate;

  @Column(name = "remind_time", nullable = false)
  private LocalTime remindTime;

  @JsonIgnore
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @PrePersist
  public void prePersist() {
    if (createdAt == null) {
      createdAt = LocalDateTime.now();
    }
    if (reminderTime != null) {
      if (remindDate == null) {
        remindDate = reminderTime.toLocalDate();
      }
      if (remindTime == null) {
        remindTime = reminderTime.toLocalTime();
      }
    }
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDescription() { return description; }
  public void setDescription(String description) { this.description = description; }
  public LocalDateTime getReminderTime() { return reminderTime; }
  public void setReminderTime(LocalDateTime reminderTime) { this.reminderTime = reminderTime; }
  public LocalDate getRemindDate() { return remindDate; }
  public void setRemindDate(LocalDate remindDate) { this.remindDate = remindDate; }
  public LocalTime getRemindTime() { return remindTime; }
  public void setRemindTime(LocalTime remindTime) { this.remindTime = remindTime; }
  public User getUser() { return user; }
  public void setUser(User user) { this.user = user; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
