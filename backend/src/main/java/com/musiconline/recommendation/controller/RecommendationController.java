package com.musiconline.recommendation.controller;

import com.musiconline.common.api.ApiResponse;
import com.musiconline.recommendation.dto.RecommendationView;
import com.musiconline.recommendation.service.RecommendationService;
import com.musiconline.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/api/recommendations")
    public ApiResponse<RecommendationView> recommend(
            @RequestParam(defaultValue = "8") int limit,
            @AuthenticationPrincipal AuthUser principal) {
        Long userId = principal == null ? null : principal.getId();
        return ApiResponse.ok(recommendationService.recommend(userId, limit));
    }
}
