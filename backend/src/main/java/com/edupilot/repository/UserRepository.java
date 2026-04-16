package com.edupilot.repository;

import com.edupilot.entity.RoleType;
import com.edupilot.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);

  List<User> findByRole(RoleType role);
}
