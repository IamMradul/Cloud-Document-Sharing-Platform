package com.clouddocs.share;

import java.time.LocalDateTime;
import java.util.UUID;

record PublicFileResponse(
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