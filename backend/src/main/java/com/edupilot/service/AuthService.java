package com.edupilot.service;

import com.edupilot.dto.AuthRequest;
import com.edupilot.dto.AuthResponse;
import com.edupilot.dto.RegisterRequest;
import com.edupilot.entity.Role;
import com.edupilot.entity.RoleType;
import com.edupilot.entity.User;
import com.edupilot.repository.RoleRepository;
import com.edupilot.repository.UserRepository;
import com.edupilot.security.JwtService;
import jakarta.validation.ValidationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final PasswordEncoder encoder;
  private final AuthenticationManager am;
  private final UserDetailsService uds;
  private final JwtService jwtService;

  public AuthService(
      UserRepository userRepository,
      RoleRepository roleRepository,
      PasswordEncoder encoder,
      AuthenticationManager am,
      UserDetailsService uds,
      JwtService jwtService) {
    this.userRepository = userRepository;
    this.roleRepository = roleRepository;
    this.encoder = encoder;
    this.am = am;
    this.uds = uds;
    this.jwtService = jwtService;
  }

  public AuthResponse register(RegisterRequest r) {
    log.info("Register attempt: name={}, email={}, role={}", r.name(), r.email(), r.role());
    validateRegisterPayload(r);

    if (userRepository.findByEmail(r.email().trim()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
    }

    RoleType requestedRole = normalizeRegisterRole(r.role());
    Role role = getOrCreateRole(requestedRole);

    User u = new User();
    u.setFullName(r.name().trim());
    u.setEmail(r.email().trim().toLowerCase());
    u.setRole(requestedRole);
    u.setPassword(encoder.encode(r.password()));
    u.getRoles().add(role);
    try {
      userRepository.save(u);
    } catch (DataIntegrityViolationException ex) {
      log.error("Register failed due to data constraint for email={}", r.email(), ex);
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
    }
    log.info("User registered successfully: email={}", u.getEmail());
    return build(u);
  }

  public AuthResponse login(AuthRequest r) {
    if (r == null || r.email() == null || r.password() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
    }
    String email = r.email().trim().toLowerCase();
    String password = r.password().trim();
    if (email.isBlank() || password.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required");
    }
    log.info("Login attempt for email={}", email);
    try {
      am.authenticate(new UsernamePasswordAuthenticationToken(email, password));
      User user =
          userRepository
              .findByEmail(email)
              .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
      log.info("User logged in successfully: email={}", user.getEmail());
      return build(user);
    } catch (BadCredentialsException ex) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    } catch (DisabledException ex) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
    } catch (AuthenticationException ex) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login failed");
    }
  }

  public AuthResponse googleLogin(String email, String fullName) {
    User u =
        userRepository
            .findByEmail(email)
            .orElseGet(
                () -> {
                  Role role = getOrCreateRole(RoleType.STUDENT);
                  User n = new User();
                  n.setEmail(email);
                  n.setFullName(fullName);
                  n.setRole(RoleType.STUDENT);
                  n.getRoles().add(role);
                  return userRepository.save(n);
                });
    if (u.getRole() == null) {
      u.setRole(RoleType.STUDENT);
      userRepository.save(u);
    }
    return build(u);
  }

  private void validateRegisterPayload(RegisterRequest r) {
    if (r == null) {
      throw new ValidationException("Request body is required");
    }
    if (r.name() == null || r.name().trim().isBlank()) {
      throw new ValidationException("Name is required");
    }
    if (r.email() == null || r.email().trim().isBlank()) {
      throw new ValidationException("Email is required");
    }
    if (r.password() == null || r.password().trim().isBlank()) {
      throw new ValidationException("Password is required");
    }
    if (r.password().trim().length() < 6) {
      throw new ValidationException("Password must be at least 6 characters");
    }
  }

  private RoleType normalizeRegisterRole(String role) {
    if (role == null || role.trim().isBlank()) {
      return RoleType.STUDENT;
    }
    RoleType requested;
    try {
      requested = RoleType.valueOf(role.trim().toUpperCase());
    } catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT or TEACHER");
    }
    if (requested != RoleType.STUDENT && requested != RoleType.TEACHER) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STUDENT or TEACHER");
    }
    return requested;
  }

  private Role getOrCreateRole(RoleType roleType) {
    return roleRepository
        .findByName(roleType)
        .orElseGet(
            () -> {
              log.warn("Role {} missing in DB. Creating it automatically.", roleType);
              Role newRole = new Role();
              newRole.setName(roleType);
              return roleRepository.save(newRole);
            });
  }

  private AuthResponse build(User u) {
    String token = jwtService.generateToken(uds.loadUserByUsername(u.getEmail()));
    RoleType resolvedRole = u.getRole();
    if (resolvedRole == null) {
      String fallbackRole =
          u.getRoles().stream()
              .map(v -> v.getName().name())
              .filter(name -> name.equals(RoleType.STUDENT.name()) || name.equals(RoleType.TEACHER.name()))
              .findFirst()
              .orElse(RoleType.STUDENT.name());
      resolvedRole = RoleType.valueOf(fallbackRole);
      u.setRole(resolvedRole);
      userRepository.save(u);
    }
    return new AuthResponse(token, u.getId(), u.getFullName(), resolvedRole.name());
  }
}
