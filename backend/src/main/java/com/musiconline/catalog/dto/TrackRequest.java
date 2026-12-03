package com.musiconline.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TrackRequest(
        Long albumId,
        @NotNull Long artistId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 50) String genre,
        @NotNull @Min(1) Integer durationSeconds,
        @NotBlank @Size(max = 255) String audioUrl,
        @Size(max = 255) String coverUrl
) {
}
