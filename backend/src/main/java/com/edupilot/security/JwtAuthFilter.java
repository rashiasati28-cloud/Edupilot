package com.edupilot.security;
import jakarta.servlet.*; import jakarta.servlet.http.*; import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter; import java.io.IOException;
@Component public class JwtAuthFilter extends OncePerRequestFilter{
  private final JwtService jwtService; private final CustomUserDetailsService uds;
  public JwtAuthFilter(JwtService jwtService, CustomUserDetailsService uds){this.jwtService=jwtService;this.uds=uds;}
  @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
    String h=req.getHeader("Authorization"); if(h==null || !h.startsWith("Bearer ")){ chain.doFilter(req,res); return; }
    String jwt=h.substring(7); String email=jwtService.extractUsername(jwt);
    if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null){ var ud=uds.loadUserByUsername(email); if(jwtService.isTokenValid(jwt, ud)){ var auth=new UsernamePasswordAuthenticationToken(ud,null,ud.getAuthorities()); auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req)); SecurityContextHolder.getContext().setAuthentication(auth);} }
    chain.doFilter(req,res);
  }
}
