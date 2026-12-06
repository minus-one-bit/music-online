package com.musiconline.external.dto;

/**
 * 外部曲库中的一首歌。前端只做在线试听，不落库、不重新分发音频。
 */
public record ExternalTrack(
        String id,
        String title,
        String artistName,
        String albumTitle,
        Integer durationSeconds,
        String audioUrl,
        String coverUrl,
        String licenseUrl,
        String licenseLabel,
        String sourceUrl,
        String provider
) {
}
