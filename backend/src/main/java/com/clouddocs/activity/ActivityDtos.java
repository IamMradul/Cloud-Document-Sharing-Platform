package com.clouddocs.activity;

import com.clouddocs.model.ActivityAction;

import java.time.LocalDateTime;

record ActivityResponse(String id, String userId, String fileId, ActivityAction action, String metadata, LocalDateTime createdAt) {}
record ActivityFeedResponse(java.util.List<ActivityResponse> items) {}
