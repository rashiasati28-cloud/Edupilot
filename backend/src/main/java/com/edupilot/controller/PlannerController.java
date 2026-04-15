package com.edupilot.controller;
import com.edupilot.dto.ScheduleSuggestionResponse; import com.edupilot.service.PlannerService; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/planner") @CrossOrigin
public class PlannerController{
  private final PlannerService plannerService; public PlannerController(PlannerService plannerService){this.plannerService=plannerService;}
  @GetMapping("/suggestions/{userId}") public ResponseEntity<ScheduleSuggestionResponse> suggest(@PathVariable Long userId){return ResponseEntity.ok(plannerService.suggestForUser(userId));}
}
