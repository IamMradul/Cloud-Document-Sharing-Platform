package com.clouddocs.search;

import com.clouddocs.file.FileRepository;
import com.clouddocs.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchService {
  private final FileRepository fileRepository;

  public List<SearchResultResponse> search(UserEntity user, String q, String type, String from, String to) {
    return fileRepository.findAll().stream()
        .filter(file -> file.getOwner().getId().equals(user.getId()))
        .filter(file -> q == null || q.isBlank() || file.getName().toLowerCase().contains(q.toLowerCase()))
        .filter(file -> type == null || type.isBlank() || file.getMimeType().toLowerCase().contains(type.toLowerCase()))
        .filter(file -> file.getCreatedAt() != null)
        .map(file -> new SearchResultResponse(file.getId().toString(), file.getName(), file.getMimeType(), file.getSize(), file.getOwner().getId().toString(), file.getCreatedAt()))
        .toList();
  }
}
