package com.clouddocs.share;

import com.clouddocs.file.FileEntity;
import com.clouddocs.file.FileRepository;
import com.clouddocs.user.UserEntity;
import com.clouddocs.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShareService {
  private final FileRepository fileRepository;
  private final UserRepository userRepository;
  private final ShareRepository shareRepository;
  private final PublicLinkRepository publicLinkRepository;

  @Transactional
  public ShareResponse invite(UserEntity sharedBy, UUID fileId, ShareInviteRequest request) {
    FileEntity file = requireOwnedFile(sharedBy, fileId);
    UserEntity sharedWith = userRepository.findByEmailIgnoreCase(request.email()).orElseThrow();
    ShareEntity share = shareRepository.findByFile_IdAndSharedWith_Id(fileId, sharedWith.getId())
        .orElse(ShareEntity.builder().file(file).sharedBy(sharedBy).sharedWith(sharedWith).createdAt(LocalDateTime.now()).build());
    share.setRole(request.role());
    share.setCreatedAt(LocalDateTime.now());
    share = shareRepository.save(share);
    return toResponse(share);
  }

  public List<ShareResponse> collaborators(UserEntity owner, UUID fileId) {
    requireOwnedFile(owner, fileId);
    return shareRepository.findByFile_Id(fileId).stream().map(this::toResponse).toList();
  }

  @Transactional
  public ShareResponse updateRole(UserEntity owner, UUID fileId, UUID userId, UpdateShareRoleRequest request) {
    requireOwnedFile(owner, fileId);
    ShareEntity share = shareRepository.findByFile_IdAndSharedWith_Id(fileId, userId).orElseThrow();
    share.setRole(request.role());
    return toResponse(shareRepository.save(share));
  }

  @Transactional
  public void revoke(UserEntity owner, UUID fileId, UUID userId) {
    requireOwnedFile(owner, fileId);
    shareRepository.findByFile_IdAndSharedWith_Id(fileId, userId).ifPresent(shareRepository::delete);
  }

  @Transactional
  public PublicLinkResponse generateLink(UserEntity owner, UUID fileId, PublicLinkRequest request) {
    FileEntity file = requireOwnedFile(owner, fileId);
    String token = UUID.randomUUID().toString().replace("-", "");
    PublicLinkEntity link = PublicLinkEntity.builder()
        .file(file)
        .token(token)
        .expiresAt(LocalDateTime.now().plusDays(Math.max(1, request.expiryDays())))
        .active(true)
        .build();
    link = publicLinkRepository.save(link);
    return new PublicLinkResponse(link.getToken(), link.getExpiresAt(), link.isActive());
  }

  public List<SharedFileResponse> sharedWithMe(UserEntity user) {
    return shareRepository.findAll().stream()
        .filter(share -> share.getSharedWith().getId().equals(user.getId()))
        .map(share -> new SharedFileResponse(share.getFile().getId().toString(), share.getFile().getName(), share.getSharedBy().getEmail(), share.getRole()))
        .toList();
  }

  public FileEntity publicFile(String token) {
    return requireActivePublicLink(token).getFile();
  }

  public PublicFileResponse publicMetadata(String token) {
    return toPublicResponse(publicFile(token));
  }

  public String publicObjectKey(String token) {
    return publicFile(token).getMinioObjectKey();
  }

  private PublicLinkEntity requireActivePublicLink(String token) {
    PublicLinkEntity link = publicLinkRepository.findByTokenAndActiveTrue(token)
        .orElseThrow(() -> new IllegalArgumentException("Public link not found"));
    if (link.getExpiresAt() != null && link.getExpiresAt().isBefore(LocalDateTime.now())) {
      link.setActive(false);
      publicLinkRepository.save(link);
      throw new IllegalArgumentException("Public link expired");
    }
    return link;
  }

  private FileEntity requireOwnedFile(UserEntity owner, UUID fileId) {
    FileEntity file = fileRepository.findById(fileId).orElseThrow();
    if (!file.getOwner().getId().equals(owner.getId())) {
      throw new IllegalArgumentException("Forbidden");
    }
    return file;
  }

  private ShareResponse toResponse(ShareEntity share) {
    return new ShareResponse(share.getId().toString(), share.getFile().getId().toString(), share.getSharedBy().getEmail(), share.getSharedWith().getEmail(), share.getRole(), share.getCreatedAt());
  }

  private PublicFileResponse toPublicResponse(FileEntity file) {
    return new PublicFileResponse(file.getId().toString(), file.getName(), file.getMimeType(), file.getSize(),
        file.getFolder() == null ? null : file.getFolder().getId(), file.getOwner().getId().toString(), file.isDeleted(), file.getCreatedAt(), file.getUpdatedAt());
  }
}
