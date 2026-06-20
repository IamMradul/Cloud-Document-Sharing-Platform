package com.clouddocs.activity;

import com.clouddocs.file.FileEntity;
import com.clouddocs.model.ActivityAction;
import com.clouddocs.user.UserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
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
@Table(name = "activity_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLogEntity {
  @Id
  @GeneratedValue
  @UuidGenerator
  private UUID id;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private UserEntity user;

  @ManyToOne
  @JoinColumn(name = "file_id")
  private FileEntity file;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ActivityAction action;

  @Column(columnDefinition = "text")
  private String metadata;

  @Column(name = "created_at", nullable = false)
  private LocalDateTime createdAt;
}
