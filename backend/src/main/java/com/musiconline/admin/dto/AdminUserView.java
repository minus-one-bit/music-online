package com.musiconline.admin.dto;

import com.musiconline.user.entity.AppUser;

import java.time.LocalDateTime;

public record AdminUserView(
        Long id,
        String username,
        String email,
        String displayName,
        String role,
        Integer status,
        LocalDateTime createdAt
) {
    public static AdminUserView from(AppUser user) {
        return new AdminUserView(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
