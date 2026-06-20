package com.clouddocs.folder;

import com.clouddocs.file.FileEntity;
import com.clouddocs.file.FileRepository;
import com.clouddocs.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FolderService {
  private final FolderRepository folderRepository;
  private final FileRepository fileRepository;

  @Transactional
  public FolderResponse create(UserEntity owner, CreateFolderRequest request) {
    FolderEntity folder = FolderEntity.builder()
        .name(request.name())
        .parentId(request.parentId())
        .owner(owner)
        .createdAt(LocalDateTime.now())
        .updatedAt(LocalDateTime.now())
        .build();
    folder = folderRepository.save(folder);
    return toResponse(folder);
  }

  @Transactional
  public FolderResponse rename(UserEntity owner, UUID folderId, RenameFolderRequest request) {
    FolderEntity folder = requireFolder(folderId, owner.getId());
    folder.setName(request.name());
    folder.setUpdatedAt(LocalDateTime.now());
    return toResponse(folderRepository.save(folder));
  }

  @Transactional
  public void delete(UserEntity owner, UUID folderId) {
    FolderEntity folder = requireFolder(folderId, owner.getId());
    fileRepository.findByFolder_Id(folderId).forEach(file -> {
      file.setFolder(null);
      fileRepository.save(file);
    });
    folderRepository.delete(folder);
  }

  @Transactional
  public void move(UserEntity owner, MoveRequest request) {
    if (request.fileId() != null) {
      FileEntity file = fileRepository.findById(request.fileId()).orElseThrow();
      if (!file.getOwner().getId().equals(owner.getId())) {
        throw new IllegalArgumentException("Forbidden");
      }
      file.setFolder(request.targetFolderId() == null ? null : folderRepository.findById(request.targetFolderId()).orElse(null));
      file.setUpdatedAt(LocalDateTime.now());
      fileRepository.save(file);
    }
    if (request.folderId() != null) {
      FolderEntity folder = requireFolder(request.folderId(), owner.getId());
      folder.setParentId(request.targetFolderId());
      folder.setUpdatedAt(LocalDateTime.now());
      folderRepository.save(folder);
    }
  }

  public List<FolderResponse> list(UserEntity owner) {
    return folderRepository.findByOwner_Id(owner.getId()).stream().map(this::toResponse).toList();
  }

  private FolderEntity requireFolder(UUID folderId, UUID ownerId) {
    FolderEntity folder = folderRepository.findById(folderId).orElseThrow();
    if (!folder.getOwner().getId().equals(ownerId)) {
      throw new IllegalArgumentException("Forbidden");
    }
    return folder;
  }

  private FolderResponse toResponse(FolderEntity folder) {
    return new FolderResponse(folder.getId().toString(), folder.getName(), folder.getParentId());
  }
}
