package com.clouddocs.share;

import com.clouddocs.file.FileEntity;
import com.clouddocs.model.ShareRole;
import com.clouddocs.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "shares")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareEntity {
  @Id
  @GeneratedValue
  @UuidGenerator
  private UUID id;

  @ManyToOne
  @JoinColumn(name = "file_id", nullable = false)
  private FileEntity file;

  @ManyToOne
  @JoinColumn(name = "shared_by", nullable = false)
  private UserEntity sharedBy;

  @ManyToOne
  @JoinColumn(name = "shared_with", nullable = false)
  private UserEntity sharedWith;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ShareRole role;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;
}
