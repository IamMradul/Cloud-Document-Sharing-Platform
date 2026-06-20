package com.clouddocs.share;

import com.clouddocs.file.FileEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "public_links")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicLinkEntity {
  @Id
  @GeneratedValue
  @UuidGenerator
  private UUID id;

  @ManyToOne
  @JoinColumn(name = "file_id", nullable = false)
  private FileEntity file;

  @Column(nullable = false, unique = true)
  private String token;

  @Column(name = "expires_at", nullable = false)
  private LocalDateTime expiresAt;

  @Column(name = "is_active", nullable = false)
  private boolean active;
}
