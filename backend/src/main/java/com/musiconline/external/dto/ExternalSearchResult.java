package com.musiconline.external.dto;

import java.util.List;

/**
 * 外部搜索结果的缓存载体（Redis / 本地缓存共用）。
 */
public record ExternalSearchResult(
        List<ExternalTrack> items,
        String query,
        String provider
) {
}
