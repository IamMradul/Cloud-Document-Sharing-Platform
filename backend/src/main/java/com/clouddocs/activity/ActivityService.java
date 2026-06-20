package com.clouddocs.activity;

import com.clouddocs.file.FileEntity;
import com.clouddocs.model.ActivityAction;
import com.clouddocs.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityService {
  private final ActivityLogRepository repository;

  public void log(UserEntity user, FileEntity file, ActivityAction action, String metadata) {
    repository.save(ActivityLogEntity.builder()
        .user(user)
        .file(file)
        .action(action)
        .metadata(metadata)
        .createdAt(LocalDateTime.now())
        .build());
  }

  public List<ActivityResponse> feed(UserEntity user, Pageable pageable) {
    return repository.findByUser_IdOrderByCreatedAtDesc(user.getId(), pageable).stream()
        .map(activity -> new ActivityResponse(activity.getId().toString(), activity.getUser().getId().toString(),
            activity.getFile() == null ? null : activity.getFile().getId().toString(), activity.getAction(), activity.getMetadata(), activity.getCreatedAt()))
        .toList();
  }
}
