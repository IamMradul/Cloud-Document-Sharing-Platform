package com.clouddocs.share;

import com.clouddocs.auth.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
public class ShareController {
  private final AuthService authService;
  private final ShareService shareService;

  @PostMapping("/{fileId}/share")
  public ShareResponse invite(Authentication authentication, @PathVariable UUID fileId, @RequestBody ShareInviteRequest request) {
    return shareService.invite(authService.currentUser(authentication.getName()), fileId, request);
  }

  @GetMapping("/{fileId}/share")
  public List<ShareResponse> collaborators(Authentication authentication, @PathVariable UUID fileId) {
    return shareService.collaborators(authService.currentUser(authentication.getName()), fileId);
  }

  @PutMapping("/{fileId}/share/{userId}")
  public ShareResponse update(Authentication authentication, @PathVariable UUID fileId, @PathVariable UUID userId, @RequestBody UpdateShareRoleRequest request) {
    return shareService.updateRole(authService.currentUser(authentication.getName()), fileId, userId, request);
  }

  @DeleteMapping("/{fileId}/share/{userId}")
  public void revoke(Authentication authentication, @PathVariable UUID fileId, @PathVariable UUID userId) {
    shareService.revoke(authService.currentUser(authentication.getName()), fileId, userId);
  }

  @PostMapping("/{fileId}/link")
  public PublicLinkResponse publicLink(Authentication authentication, @PathVariable UUID fileId, @RequestBody PublicLinkRequest request) {
    return shareService.generateLink(authService.currentUser(authentication.getName()), fileId, request);
  }

  @GetMapping("/shared-with-me")
  public List<SharedFileResponse> sharedWithMe(Authentication authentication) {
    return shareService.sharedWithMe(authService.currentUser(authentication.getName()));
  }
}
