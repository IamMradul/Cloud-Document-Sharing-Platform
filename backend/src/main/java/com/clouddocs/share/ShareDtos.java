package com.clouddocs.share;

import com.clouddocs.model.ShareRole;

import java.time.LocalDateTime;
import java.util.List;

record ShareInviteRequest(String email, ShareRole role) {}
record UpdateShareRoleRequest(ShareRole role) {}
record PublicLinkRequest(int expiryDays) {}
record ShareResponse(String id, String fileId, String sharedBy, String sharedWith, ShareRole role, LocalDateTime createdAt) {}
record PublicLinkResponse(String token, LocalDateTime expiresAt, boolean active) {}
record SharedFileResponse(String fileId, String fileName, String sharedBy, ShareRole role) {}
record ShareListResponse(List<ShareResponse> collaborators) {}
