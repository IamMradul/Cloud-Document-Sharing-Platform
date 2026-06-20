package com.clouddocs.user;

record UpdateUserRequest(String name, String avatarUrl, String password) {}

record StorageUsageResponse(long quotaBytes, long usedBytes, long freeBytes) {}

record UserProfileResponse(
    String id,
    String name,
    String email,
    String avatarUrl,
    long storageQuota,
    long storageUsed
) {}
