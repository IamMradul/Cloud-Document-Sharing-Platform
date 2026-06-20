package com.clouddocs.search;

import java.time.LocalDateTime;

record SearchResultResponse(String id, String name, String mimeType, long size, String ownerId, LocalDateTime createdAt) {}
