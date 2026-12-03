package com.musiconline.playlist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PlaylistRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description,
        @Size(max = 255) String coverUrl,
        @Pattern(regexp = "PUBLIC|PRIVATE", message = "visibility 只能是 PUBLIC 或 PRIVATE")
        String visibility
) {
}
