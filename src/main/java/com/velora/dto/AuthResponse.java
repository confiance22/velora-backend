package com.velora.dto;

/**
 * Exact auth payload expected by the frontend: a JWT and the authenticated user.
 */
public record AuthResponse(String token, UserResponse user) {
}
