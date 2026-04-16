package com.edupilot.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*; import java.time.LocalDateTime; import java.util.*;
@Entity @Table(name = "users")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable=false) private String fullName;
  @Column(nullable=false, unique=true) private String email;
  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20, columnDefinition = "VARCHAR(20) DEFAULT 'STUDENT'")
  private RoleType role = RoleType.STUDENT;
  @JsonIgnore
  private String password; private boolean enabled=true;
  @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
  @ManyToMany(fetch = FetchType.EAGER) @JoinTable(name="user_roles",joinColumns=@JoinColumn(name="user_id"),inverseJoinColumns=@JoinColumn(name="role_id"))
  private Set<Role> roles = new HashSet<>();
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getName(){return fullName;} public void setName(String name){this.fullName=name;}
  public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
  public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
  public RoleType getRole(){return role;} public void setRole(RoleType role){this.role=role;}
  public String getPassword(){return password;} public void setPassword(String password){this.password=password;}
  public boolean isEnabled(){return enabled;} public void setEnabled(boolean enabled){this.enabled=enabled;}
  public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
  public Set<Role> getRoles(){return roles;} public void setRoles(Set<Role> roles){this.roles=roles;}
  @PrePersist public void applyDefaults(){ if(role==null) role=RoleType.STUDENT; }
}
