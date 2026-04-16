package com.edupilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="tasks")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Task{
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String title; @Column(columnDefinition="TEXT") private String description;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private TaskPriority priority=TaskPriority.MEDIUM;
  private LocalDateTime deadline; private boolean completed=false;
  @JsonIgnore
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="assigned_to") private User assignedTo;
  @JsonIgnore
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by") private User createdBy;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
  public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
  public TaskPriority getPriority(){return priority;} public void setPriority(TaskPriority priority){this.priority=priority;}
  public LocalDateTime getDeadline(){return deadline;} public void setDeadline(LocalDateTime deadline){this.deadline=deadline;}
  public boolean isCompleted(){return completed;} public void setCompleted(boolean completed){this.completed=completed;}
  public User getAssignedTo(){return assignedTo;} public void setAssignedTo(User assignedTo){this.assignedTo=assignedTo;}
  public User getCreatedBy(){return createdBy;} public void setCreatedBy(User createdBy){this.createdBy=createdBy;}
}
