package com.clouddocs.auth;

record RegisterRequest(String name, String email, String password) {}

record LoginRequest(String email, String password) {}

record RefreshRequest(String refreshToken) {}

record LogoutRequest(String accessToken) {}

record AuthResponse(String accessToken, String refreshToken, String userId, String name, String email) {}
