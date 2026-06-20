package com.clouddocs.user;

import com.clouddocs.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository userRepository;
  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final AppProperties properties;

  @Transactional
  public UserProfileResponse updateMe(UserEntity user, UpdateUserRequest request) {
    if (request.name() != null && !request.name().isBlank()) {
      user.setName(request.name());
    }
    if (request.avatarUrl() != null) {
      user.setAvatarUrl(request.avatarUrl());
    }
    if (request.password() != null && !request.password().isBlank()) {
      user.setPasswordHash(passwordEncoder.encode(request.password()));
    }
    return userMapper.toResponse(userRepository.save(user));
  }

  public StorageUsageResponse storageUsage(UserEntity user) {
    long quota = user.getStorageQuota() > 0 ? user.getStorageQuota() : properties.storage().quotaBytes();
    long used = user.getStorageUsed();
    return new StorageUsageResponse(quota, used, Math.max(0, quota - used));
  }

  public UserEntity requireUserByEmail(String email) {
    return userRepository.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}
