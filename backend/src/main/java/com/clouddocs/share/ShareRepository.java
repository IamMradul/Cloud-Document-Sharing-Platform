package com.clouddocs.share;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShareRepository extends JpaRepository<ShareEntity, UUID> {
  List<ShareEntity> findByFile_Id(UUID fileId);
  Optional<ShareEntity> findByFile_IdAndSharedWith_Id(UUID fileId, UUID sharedWithId);
}
