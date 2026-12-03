package com.musiconline.history.controller;

import com.musiconline.catalog.dto.TrackView;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.history.service.HistoryService;
import com.musiconline.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me/history")
@RequiredArgsConstructor
public class HistoryController {

    private final HistoryService historyService;

    @GetMapping
    public ApiResponse<List<TrackView>> recent(@AuthenticationPrincipal AuthUser principal,
                                               @RequestParam(defaultValue = "30") int limit) {
        return ApiResponse.ok(historyService.recent(principal.getId(), limit));
    }
}
