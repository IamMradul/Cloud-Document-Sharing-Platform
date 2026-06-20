package com.clouddocs.auth;

import com.clouddocs.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtService {
  private final AppProperties properties;

  public String generateAccessToken(UUID userId, String email) {
    return generateToken(userId, email, properties.jwt().accessMinutes() * 60_000L, List.of("USER"));
  }

  public String generateRefreshToken(UUID userId, String email) {
    return generateToken(userId, email, properties.jwt().refreshDays() * 24L * 60L * 60L * 1000L, List.of("REFRESH"));
  }

  public Claims parseClaims(String token) {
    return Jwts.parser().verifyWith(secretKey()).build().parseSignedClaims(token).getPayload();
  }

  public UUID extractUserId(String token) {
    return UUID.fromString(parseClaims(token).getSubject());
  }

  public String extractEmail(String token) {
    return parseClaims(token).get("email", String.class);
  }

  public boolean isTokenValid(String token) {
    try {
      parseClaims(token);
      return true;
    } catch (Exception ignored) {
      return false;
    }
  }

  private String generateToken(UUID userId, String email, long ttlMs, List<String> roles) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(userId.toString())
        .claim("email", email)
        .claim("roles", roles)
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusMillis(ttlMs)))
        .signWith(secretKey())
        .compact();
  }

  private SecretKey secretKey() {
    byte[] keyBytes = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
    if (keyBytes.length < 32) {
      byte[] padded = new byte[32];
      System.arraycopy(keyBytes, 0, padded, 0, Math.min(keyBytes.length, 32));
      keyBytes = padded;
    }
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
