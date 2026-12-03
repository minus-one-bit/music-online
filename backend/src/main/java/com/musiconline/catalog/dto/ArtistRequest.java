package com.musiconline.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtistRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 1000) String bio,
        @Size(max = 255) String avatarUrl
) {
}
