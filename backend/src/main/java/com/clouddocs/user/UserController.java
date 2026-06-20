package com.clouddocs.user;

import com.clouddocs.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
  private final AuthService authService;
  private final UserService userService;
  private final UserMapper userMapper;

  @GetMapping("/me")
  public UserProfileResponse me(Authentication authentication) {
    return userMapper.toResponse(authService.currentUser(authentication.getName()));
  }

  @PutMapping("/me")
  public UserProfileResponse updateMe(Authentication authentication, @RequestBody UpdateUserRequest request) {
    return userService.updateMe(authService.currentUser(authentication.getName()), request);
  }

  @GetMapping("/me/storage")
  public StorageUsageResponse storage(Authentication authentication) {
    return userService.storageUsage(authService.currentUser(authentication.getName()));
  }
}
