package com.edupilot.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.io.Decoders; import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.stereotype.Service;
import javax.crypto.SecretKey; import java.util.Date; import java.util.function.Function;
@Service public class JwtService {
  @Value("${app.jwt.secret}") private String jwtSecret; @Value("${app.jwt.expiration-ms}") private long jwtExpiration;
  public String extractUsername(String token){return extractClaim(token, Claims::getSubject);}
  public <T> T extractClaim(String token, Function<Claims,T> resolver){return resolver.apply(Jwts.parser().verifyWith(getSignInKey()).build().parseSignedClaims(token).getPayload());}
  public String generateToken(UserDetails user){return Jwts.builder().subject(user.getUsername()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+jwtExpiration)).signWith(getSignInKey()).compact();}
  public boolean isTokenValid(String token, UserDetails user){return extractUsername(token).equals(user.getUsername()) && !extractClaim(token, Claims::getExpiration).before(new Date());}
  private SecretKey getSignInKey(){return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));}
}
