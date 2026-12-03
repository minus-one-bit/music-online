package com.musiconline.catalog.controller;

import com.musiconline.catalog.service.TrackService;
import com.musiconline.common.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenreController {

    private final TrackService trackService;

    @GetMapping
    public ApiResponse<List<String>> list() {
        return ApiResponse.ok(trackService.genres());
    }
}
