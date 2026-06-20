package com.clouddocs.auth;

import com.clouddocs.config.AppProperties;
import com.clouddocs.user.UserEntity;
import com.clouddocs.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final RedisTemplate<String, String> redisTemplate;
  private final AppProperties properties;

  @Transactional
  public AuthResponse register(RegisterRequest request) {
    userRepository.findByEmailIgnoreCase(request.email()).ifPresent(user -> {
      throw new IllegalArgumentException("Email already in use");
    });
    UserEntity user = UserEntity.builder()
        .name(request.name())
        .email(request.email().toLowerCase())
        .passwordHash(passwordEncoder.encode(request.password()))
        .storageQuota(properties.storage().quotaBytes())
        .storageUsed(0)
        .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
        .build();
    user = userRepository.save(user);
    return issueTokens(user);
  }

  public AuthResponse login(LoginRequest request) {
    UserEntity user = userRepository.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
      throw new IllegalArgumentException("Invalid credentials");
    }
    return issueTokens(user);
  }

  public AuthResponse refresh(RefreshRequest request) {
    if (!jwtService.isTokenValid(request.refreshToken())) {
      throw new IllegalArgumentException("Invalid refresh token");
    }
    UUID userId = jwtService.extractUserId(request.refreshToken());
    String email = jwtService.extractEmail(request.refreshToken());
    String stored = redisTemplate.opsForValue().get(refreshKey(userId));
    if (stored == null || !stored.equals(request.refreshToken())) {
      throw new IllegalArgumentException("Refresh token expired");
    }
    UserEntity user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
    String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
    return new AuthResponse(accessToken, request.refreshToken(), user.getId().toString(), user.getName(), email);
  }

  public void logout(String accessToken) {
    if (accessToken != null && !accessToken.isBlank()) {
      redisTemplate.opsForValue().set("blacklist:" + accessToken, "1", 15, TimeUnit.MINUTES);
    }
  }

  public UserEntity currentUser(String email) {
    return userRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
  }

  private AuthResponse issueTokens(UserEntity user) {
    String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
    String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());
    redisTemplate.opsForValue().set(refreshKey(user.getId()), refreshToken, properties.jwt().refreshDays(), TimeUnit.DAYS);
    return new AuthResponse(accessToken, refreshToken, user.getId().toString(), user.getName(), user.getEmail());
  }

  private String refreshKey(UUID userId) {
    return "refresh:" + userId;
  }
}
