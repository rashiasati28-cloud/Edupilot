package com.edupilot.security;
import com.edupilot.entity.User; import com.edupilot.repository.UserRepository; import org.springframework.security.core.userdetails.*; import org.springframework.security.core.authority.SimpleGrantedAuthority; import org.springframework.stereotype.Service;
@Service public class CustomUserDetailsService implements UserDetailsService{
  private final UserRepository userRepository; public CustomUserDetailsService(UserRepository userRepository){this.userRepository=userRepository;}
  @Override public UserDetails loadUserByUsername(String username){ User user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found")); return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword()==null?"":user.getPassword(), user.getRoles().stream().map(r -> new SimpleGrantedAuthority("ROLE_"+r.getName())).toList());}
}
