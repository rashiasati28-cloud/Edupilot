package com.edupilot.service;
import com.edupilot.entity.Task; import org.springframework.http.*; import org.springframework.stereotype.Service; import org.springframework.web.client.RestTemplate; import java.time.format.DateTimeFormatter; import java.util.Map;
@Service public class CalendarService{
  private final RestTemplate restTemplate = new RestTemplate();
  public ResponseEntity<String> syncTaskToGoogle(String accessToken, Task task){ if(task.getDeadline()==null) return ResponseEntity.badRequest().body("Task has no deadline."); HttpHeaders h=new HttpHeaders(); h.setBearerAuth(accessToken); h.setContentType(MediaType.APPLICATION_JSON); String iso=task.getDeadline().format(DateTimeFormatter.ISO_DATE_TIME); Map<String,Object> p=Map.of("summary",task.getTitle(),"description",task.getDescription()==null?"EduPilot task":task.getDescription(),"start",Map.of("dateTime",iso),"end",Map.of("dateTime",task.getDeadline().plusHours(1).format(DateTimeFormatter.ISO_DATE_TIME))); return restTemplate.postForEntity("https://www.googleapis.com/calendar/v3/calendars/primary/events", new HttpEntity<>(p,h), String.class);}
}
