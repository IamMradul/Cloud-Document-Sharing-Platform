package com.clouddocs.file;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FileRepository extends JpaRepository<FileEntity, UUID> {
  Page<FileEntity> findByOwner_IdAndDeleted(UUID ownerId, boolean deleted, Pageable pageable);
  Page<FileEntity> findByOwner_IdAndDeletedAndFolder_Id(UUID ownerId, boolean deleted, UUID folderId, Pageable pageable);
  List<FileEntity> findByFolder_Id(UUID folderId);
  Page<FileEntity> findByNameContainingIgnoreCaseAndOwner_IdAndDeleted(String name, UUID ownerId, boolean deleted, Pageable pageable);
}
