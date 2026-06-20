package com.clouddocs.folder;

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
@RequestMapping("/api/folders")
@RequiredArgsConstructor
public class FolderController {
  private final AuthService authService;
  private final FolderService folderService;

  @PostMapping
  public FolderResponse create(Authentication authentication, @RequestBody CreateFolderRequest request) {
    return folderService.create(authService.currentUser(authentication.getName()), request);
  }

  @PutMapping("/{folderId}")
  public FolderResponse rename(Authentication authentication, @PathVariable UUID folderId, @RequestBody RenameFolderRequest request) {
    return folderService.rename(authService.currentUser(authentication.getName()), folderId, request);
  }

  @DeleteMapping("/{folderId}")
  public void delete(Authentication authentication, @PathVariable UUID folderId) {
    folderService.delete(authService.currentUser(authentication.getName()), folderId);
  }

  @PostMapping("/move")
  public void move(Authentication authentication, @RequestBody MoveRequest request) {
    folderService.move(authService.currentUser(authentication.getName()), request);
  }

  @GetMapping
  public List<FolderResponse> list(Authentication authentication) {
    return folderService.list(authService.currentUser(authentication.getName()));
  }
}
