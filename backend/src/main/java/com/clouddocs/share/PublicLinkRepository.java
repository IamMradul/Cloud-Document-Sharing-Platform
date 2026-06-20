package com.clouddocs.share;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PublicLinkRepository extends JpaRepository<PublicLinkEntity, UUID> {
  Optional<PublicLinkEntity> findByTokenAndActiveTrue(String token);
}
