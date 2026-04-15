package com.edupilot.repository;
import com.edupilot.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface RoleRepository extends JpaRepository<Role, Long>{ Optional<Role> findByName(RoleType name); }
