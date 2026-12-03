package com.musiconline.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(max = 50) String displayName,
        @Size(max = 255) String avatarUrl,
        @Size(max = 255) String bio
) {
}
