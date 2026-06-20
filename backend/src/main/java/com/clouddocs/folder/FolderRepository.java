package com.clouddocs.folder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FolderRepository extends JpaRepository<FolderEntity, UUID> {
  List<FolderEntity> findByOwner_IdAndParentId(UUID ownerId, UUID parentId);
  List<FolderEntity> findByOwner_Id(UUID ownerId);
}
