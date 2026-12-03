package com.musiconline.favorite.controller;

import com.musiconline.catalog.dto.TrackView;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.favorite.service.FavoriteService;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping("/tracks")
    public ApiResponse<List<TrackView>> tracks(@AuthenticationPrincipal AuthUser principal) {
        return ApiResponse.ok(favoriteService.favoriteTracks(principal.getId()));
    }

    @GetMapping("/playlists")
    public ApiResponse<List<PlaylistView>> playlists(@AuthenticationPrincipal AuthUser principal) {
        return ApiResponse.ok(favoriteService.favoritePlaylists(principal.getId()));
    }

    @GetMapping("/status")
    public ApiResponse<Boolean> status(@AuthenticationPrincipal AuthUser principal,
                                       @RequestParam String targetType,
                                       @RequestParam Long targetId) {
        return ApiResponse.ok(favoriteService.isFavorited(principal.getId(), targetType, targetId));
    }

    @PostMapping("/{targetType}/{targetId}")
    public ApiResponse<Void> collect(@AuthenticationPrincipal AuthUser principal,
                                     @PathVariable String targetType,
                                     @PathVariable Long targetId) {
        favoriteService.collect(principal.getId(), targetType, targetId);
        return ApiResponse.ok("收藏成功", null);
    }

    @DeleteMapping("/{targetType}/{targetId}")
    public ApiResponse<Void> cancel(@AuthenticationPrincipal AuthUser principal,
                                    @PathVariable String targetType,
                                    @PathVariable Long targetId) {
        favoriteService.cancel(principal.getId(), targetType, targetId);
        return ApiResponse.ok("已取消收藏", null);
    }
}
