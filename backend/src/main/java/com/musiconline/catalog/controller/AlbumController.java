package com.musiconline.catalog.controller;

import com.musiconline.catalog.dto.AlbumDetail;
import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.service.AlbumService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.common.api.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/albums")
@RequiredArgsConstructor
public class AlbumController {

    private final AlbumService albumService;

    @GetMapping
    public ApiResponse<PageResponse<Album>> list(
            @RequestParam(required = false) Long artistId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(albumService.list(artistId, keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<AlbumDetail> detail(@PathVariable Long id) {
        return ApiResponse.ok(albumService.get(id));
    }
}
