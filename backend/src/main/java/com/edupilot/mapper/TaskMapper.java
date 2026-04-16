package com.edupilot.mapper;

import com.edupilot.dto.TaskDTO;
import com.edupilot.entity.Task;
import com.edupilot.entity.User;

public final class TaskMapper {
  private TaskMapper() {}

  public static TaskDTO toDto(Task task) {
    if (task == null) {
      return null;
    }
    User assignedTo = task.getAssignedTo();
    User createdBy = task.getCreatedBy();
    return new TaskDTO(
        task.getId(),
        task.getTitle(),
        task.getDescription(),
        task.getPriority() == null ? null : task.getPriority().name(),
        task.getDeadline(),
        task.isCompleted(),
        assignedTo == null ? null : assignedTo.getId(),
        assignedTo == null ? null : assignedTo.getFullName(),
        createdBy == null ? null : createdBy.getId(),
        createdBy == null ? null : createdBy.getFullName());
  }
}
