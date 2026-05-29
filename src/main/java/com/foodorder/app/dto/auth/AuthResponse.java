package com.foodorder.app.dto.auth;

import com.foodorder.app.entity.enums.Role;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        Long userId,
        String email,
        Role role
) {
    public static AuthResponse of(String token, long expiresInMs, Long userId, String email, Role role) {
        return new AuthResponse(token, "Bearer", expiresInMs, userId, email, role);
    }
}
