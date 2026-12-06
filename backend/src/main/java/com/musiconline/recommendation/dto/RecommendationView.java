package com.musiconline.recommendation.dto;

import com.musiconline.catalog.dto.TrackView;

import java.util.List;

public record RecommendationView(
        List<TrackView> items,
        boolean personalized,
        String reason
) {
}
