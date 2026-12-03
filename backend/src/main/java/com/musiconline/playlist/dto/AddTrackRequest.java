package com.musiconline.playlist.dto;

import jakarta.validation.constraints.NotNull;

public record AddTrackRequest(@NotNull Long trackId) {
}
