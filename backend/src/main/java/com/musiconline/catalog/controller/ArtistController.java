package com.musiconline.catalog.controller;

import com.musiconline.catalog.dto.ArtistDetail;
import com.musiconline.catalog.entity.Artist;
import com.musiconline.catalog.service.ArtistService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.common.api.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping
    public ApiResponse<PageResponse<Artist>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(artistService.list(keyword, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArtistDetail> detail(@PathVariable Long id) {
        return ApiResponse.ok(artistService.get(id));
    }
}
