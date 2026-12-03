package com.musiconline.playlist.controller;

import com.musiconline.common.api.ApiResponse;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.playlist.dto.AddTrackRequest;
import com.musiconline.playlist.dto.PlaylistDetail;
import com.musiconline.playlist.dto.PlaylistQuery;
import com.musiconline.playlist.dto.PlaylistRequest;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.playlist.dto.ReorderRequest;
import com.musiconline.playlist.service.PlaylistService;
import com.musiconline.security.AuthUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping
    public ApiResponse<PageResponse<PlaylistView>> list(
            @ModelAttribute PlaylistQuery query,
            @RequestParam(defaultValue = "false") boolean mine,
            @AuthenticationPrincipal AuthUser principal) {
        Long ownerId = null;
        if (mine) {
            if (principal == null) {
                throw new BusinessException(ErrorCode.UNAUTHORIZED);
            }
            ownerId = principal.getId();
        }
        return ApiResponse.ok(playlistService.list(query, ownerId));
    }

    @GetMapping("/{id}")
    public ApiResponse<PlaylistDetail> detail(@PathVariable Long id,
                                              @AuthenticationPrincipal AuthUser principal) {
        return ApiResponse.ok(playlistService.get(id, principal));
    }

    @PostMapping
    public ApiResponse<PlaylistDetail> create(@AuthenticationPrincipal AuthUser principal,
                                              @Valid @RequestBody PlaylistRequest request) {
        return ApiResponse.ok("歌单已创建", playlistService.create(principal.getId(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<PlaylistDetail> update(@PathVariable Long id,
                                              @AuthenticationPrincipal AuthUser principal,
                                              @Valid @RequestBody PlaylistRequest request) {
        return ApiResponse.ok("歌单已更新", playlistService.update(id, principal, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    @AuthenticationPrincipal AuthUser principal) {
        playlistService.delete(id, principal);
        return ApiResponse.ok("歌单已删除", null);
    }

    @PostMapping("/{id}/tracks")
    public ApiResponse<Void> addTrack(@PathVariable Long id,
                                      @AuthenticationPrincipal AuthUser principal,
                                      @Valid @RequestBody AddTrackRequest request) {
        playlistService.addTrack(id, principal, request);
        return ApiResponse.ok("已加入歌单", null);
    }

    @DeleteMapping("/{id}/tracks/{trackId}")
    public ApiResponse<Void> removeTrack(@PathVariable Long id,
                                         @PathVariable Long trackId,
                                         @AuthenticationPrincipal AuthUser principal) {
        playlistService.removeTrack(id, principal, trackId);
        return ApiResponse.ok("已移出歌单", null);
    }

    @PutMapping("/{id}/tracks/order")
    public ApiResponse<Void> reorder(@PathVariable Long id,
                                     @AuthenticationPrincipal AuthUser principal,
                                     @Valid @RequestBody ReorderRequest request) {
        playlistService.reorder(id, principal, request);
        return ApiResponse.ok("排序已更新", null);
    }
}
