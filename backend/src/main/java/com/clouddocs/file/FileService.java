package com.clouddocs.file;

import com.clouddocs.activity.ActivityService;
import com.clouddocs.config.AppProperties;
import com.clouddocs.folder.FolderEntity;
import com.clouddocs.folder.FolderRepository;
import com.clouddocs.model.ActivityAction;
import com.clouddocs.share.ShareRepository;
import com.clouddocs.user.UserEntity;
import com.clouddocs.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileService {
  private final FileRepository fileRepository;
  private final FolderRepository folderRepository;
  private final ShareRepository shareRepository;
  private final MinioStorageService storageService;
  private final UserRepository userRepository;
  private final AppProperties properties;
  private final ActivityService activityService;

  @Transactional
  public List<FileResponse> upload(UserEntity owner, UUID folderId, List<MultipartFile> files) {
    long totalSize = files.stream().mapToLong(MultipartFile::getSize).sum();
    if (owner.getStorageUsed() + totalSize > properties.storage().quotaBytes()) {
      throw new IllegalArgumentException("Storage quota exceeded");
    }
    FolderEntity folder = folderId == null ? null : folderRepository.findById(folderId).orElseThrow();
    return files.stream().map(file -> {
      String objectKey = storageService.objectKey(owner.getId(), folderId, file.getOriginalFilename() == null ? file.getName() : file.getOriginalFilename());
      storageService.upload(objectKey, file);
      FileEntity entity = FileEntity.builder()
          .name(file.getOriginalFilename() == null ? file.getName() : file.getOriginalFilename())
          .mimeType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
          .size(file.getSize())
          .minioObjectKey(objectKey)
          .folder(folder)
          .owner(owner)
          .deleted(false)
          .createdAt(LocalDateTime.now())
          .updatedAt(LocalDateTime.now())
          .build();
      FileEntity saved = fileRepository.save(entity);
      owner.setStorageUsed(owner.getStorageUsed() + file.getSize());
      userRepository.save(owner);
      activityService.log(owner, saved, ActivityAction.UPLOAD, "{\"name\":\"" + saved.getName() + "\"}");
      return toResponse(saved);
    }).toList();
  }

  public Page<FileResponse> list(UserEntity owner, UUID folderId, boolean deleted, String q, Pageable pageable) {
    Page<FileEntity> page;
    if (q != null && !q.isBlank()) {
      page = fileRepository.findByNameContainingIgnoreCaseAndOwner_IdAndDeleted(q, owner.getId(), deleted, pageable);
    } else if (folderId != null) {
      page = fileRepository.findByOwner_IdAndDeletedAndFolder_Id(owner.getId(), deleted, folderId, pageable);
    } else {
      page = fileRepository.findByOwner_IdAndDeleted(owner.getId(), deleted, pageable);
    }
    return page.map(this::toResponse);
  }

  public FileMetadataResponse get(UserEntity owner, UUID fileId) {
    return toMetadata(requireAccessibleFile(owner, fileId));
  }

  public byte[] download(UserEntity owner, UUID fileId) {
    FileEntity file = requireAccessibleFile(owner, fileId);
    activityService.log(owner, file, ActivityAction.DOWNLOAD, "{\"download\":true}");
    return storageService.download(file.getMinioObjectKey());
  }

  public byte[] downloadPublic(String objectKey) {
    return storageService.download(objectKey);
  }

  @Transactional
  public void softDelete(UserEntity owner, UUID fileId) {
    FileEntity file = requireOwnedFile(owner, fileId);
    file.setDeleted(true);
    file.setDeletedAt(LocalDateTime.now());
    file.setUpdatedAt(LocalDateTime.now());
    fileRepository.save(file);
    activityService.log(owner, file, ActivityAction.DELETE, "{\"softDelete\":true}");
  }

  @Transactional
  public void restore(UserEntity owner, UUID fileId) {
    FileEntity file = requireOwnedFile(owner, fileId);
    file.setDeleted(false);
    file.setDeletedAt(null);
    file.setUpdatedAt(LocalDateTime.now());
    fileRepository.save(file);
    activityService.log(owner, file, ActivityAction.RESTORE, "{\"restore\":true}");
  }

  @Transactional
  public void permanentDelete(UserEntity owner, UUID fileId) {
    FileEntity file = requireOwnedFile(owner, fileId);
    storageService.delete(file.getMinioObjectKey());
    fileRepository.delete(file);
  }

  @Transactional
  public void purgeDeletedFiles() {
    fileRepository.findAll().stream()
        .filter(FileEntity::isDeleted)
        .filter(file -> file.getDeletedAt() != null && file.getDeletedAt().isBefore(LocalDateTime.now().minusDays(30)))
        .forEach(fileRepository::delete);
  }

  private FileEntity requireOwnedFile(UserEntity owner, UUID fileId) {
    FileEntity file = fileRepository.findById(fileId).orElseThrow();
    if (!file.getOwner().getId().equals(owner.getId())) {
      throw new IllegalArgumentException("Forbidden");
    }
    return file;
  }

  private FileEntity requireAccessibleFile(UserEntity user, UUID fileId) {
    FileEntity file = fileRepository.findById(fileId).orElseThrow();
    boolean shared = shareRepository.findByFile_IdAndSharedWith_Id(fileId, user.getId()).isPresent();
    if (!file.getOwner().getId().equals(user.getId()) && !shared) {
      throw new IllegalArgumentException("Forbidden");
    }
    return file;
  }

  private FileResponse toResponse(FileEntity file) {
    return new FileResponse(file.getId().toString(), file.getName(), file.getMimeType(), file.getSize(),
        file.getFolder() == null ? null : file.getFolder().getId(), file.getOwner().getId().toString(), file.isDeleted(), file.getCreatedAt(), file.getUpdatedAt());
  }

  private FileMetadataResponse toMetadata(FileEntity file) {
    return new FileMetadataResponse(file.getId().toString(), file.getName(), file.getMimeType(), file.getSize(),
        file.getFolder() == null ? null : file.getFolder().getId(), file.getOwner().getId().toString(), file.isDeleted(), file.getCreatedAt(), file.getUpdatedAt());
  }
}
