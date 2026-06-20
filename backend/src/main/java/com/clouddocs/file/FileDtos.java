package com.clouddocs.file;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

record UploadRequest(UUID folderId) {}

record FileResponse(
    String id,
    String name,
    String mimeType,
    long size,
    UUID folderId,
    String ownerId,
    boolean deleted,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

record FileUploadResult(List<FileResponse> files) {}

record FileListFilter(UUID folderId, boolean deleted, String q) {}

record PublicDownloadUrlResponse(String url) {}

record FileMetadataResponse(
    String id,
    String name,
    String mimeType,
    long size,
    UUID folderId,
    String ownerId,
    boolean deleted,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
