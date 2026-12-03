package com.musiconline.auth.dto;

import com.musiconline.user.dto.UserProfile;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserProfile user
) {
    public static AuthResponse bearer(String token, long expiresInSeconds, UserProfile user) {
        return new AuthResponse(token, "Bearer", expiresInSeconds, user);
    }
}
