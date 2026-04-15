package com.edupilot.service;
import com.edupilot.dto.ScheduleSuggestionResponse; import com.edupilot.entity.Task; import com.edupilot.repository.TaskRepository; import org.springframework.stereotype.Service; import java.util.*;
@Service public class PlannerService{
  private final TaskRepository taskRepository; public PlannerService(TaskRepository taskRepository){this.taskRepository=taskRepository;}
  public ScheduleSuggestionResponse suggestForUser(Long userId){ List<Task> tasks=taskRepository.findByAssignedToId(userId); List<String> out=new ArrayList<>(); for(Task t:tasks.stream().limit(5).toList()){String slot=switch (t.getPriority()){case HIGH -> "Morning focus block (2 hrs)"; case MEDIUM -> "Afternoon block (90 mins)"; case LOW -> "Evening revision block (45 mins)";}; out.add(t.getTitle()+" -> "+slot);} if(out.isEmpty()) out.add("No tasks yet. Add tasks to get personalized suggestions."); return new ScheduleSuggestionResponse(out);}
}
