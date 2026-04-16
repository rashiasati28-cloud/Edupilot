package com.edupilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity @Table(name="notes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Note{
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String title; @Column(columnDefinition="TEXT",nullable=false) private String content;
  @JsonIgnore
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
  @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getTitle(){return title;} public void setTitle(String title){this.title=title;}
  public String getContent(){return content;} public void setContent(String content){this.content=content;}
  public User getUser(){return user;} public void setUser(User user){this.user=user;}
  public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
}
