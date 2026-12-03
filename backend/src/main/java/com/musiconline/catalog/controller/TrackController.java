package com.musiconline.catalog.controller;

import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.service.TrackService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.common.api.PageResponse;
import com.musiconline.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tracks")
@RequiredArgsConstructor
public class TrackController {

    private final TrackService trackService;

    @GetMapping
    public ApiResponse<PageResponse<TrackView>> list(@ModelAttribute TrackQuery query) {
        return ApiResponse.ok(trackService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<TrackView> detail(@PathVariable Long id) {
        return ApiResponse.ok(trackService.get(id));
    }

    @PostMapping("/{id}/play")
    public ApiResponse<Void> play(@PathVariable Long id,
                                  @AuthenticationPrincipal AuthUser principal) {
        trackService.recordPlay(id, principal == null ? null : principal.getId());
        return ApiResponse.ok();
    }
}
