package com.musiconline.user.dto;

import com.musiconline.user.entity.AppUser;

public record UserProfile(
        Long id,
        String username,
        String email,
        String displayName,
        String avatarUrl,
        String bio,
        String role
) {
    public static UserProfile from(AppUser user) {
        return new UserProfile(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getAvatarPath(),
                user.getBio(),
                user.getRole()
        );
    }
}
