package com.musiconline.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AlbumRequest(
        @NotNull Long artistId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 255) String coverUrl,
        LocalDate releaseDate,
        @Size(max = 2000) String description
) {
}
