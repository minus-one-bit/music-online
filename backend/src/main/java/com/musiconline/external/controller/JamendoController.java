package com.musiconline.external.controller;

import com.musiconline.common.api.ApiResponse;
import com.musiconline.external.dto.ExternalTrack;
import com.musiconline.external.dto.JamendoStatus;
import com.musiconline.external.service.JamendoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/external/jamendo")
@RequiredArgsConstructor
public class JamendoController {

    private final JamendoService jamendoService;

    @GetMapping("/status")
    public ApiResponse<JamendoStatus> status() {
        return ApiResponse.ok(jamendoService.status());
    }

    @GetMapping("/tracks")
    public ApiResponse<List<ExternalTrack>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.ok(jamendoService.search(q, limit));
    }
}
