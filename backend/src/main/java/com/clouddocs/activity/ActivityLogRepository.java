package com.clouddocs.activity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ActivityLogRepository extends JpaRepository<ActivityLogEntity, UUID> {
  Page<ActivityLogEntity> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
}
