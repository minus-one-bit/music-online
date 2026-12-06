package com.musiconline.assistant.controller;

import com.musiconline.assistant.dto.AssistantRequest;
import com.musiconline.assistant.dto.AssistantResponse;
import com.musiconline.assistant.dto.AssistantStatus;
import com.musiconline.assistant.service.AssistantService;
import com.musiconline.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class AssistantController {

    private final AssistantService assistantService;

    @GetMapping("/status")
    public ApiResponse<AssistantStatus> status() {
        return ApiResponse.ok(assistantService.status());
    }

    @PostMapping("/chat")
    public ApiResponse<AssistantResponse> chat(@Valid @RequestBody AssistantRequest request) {
        return ApiResponse.ok(assistantService.chat(request.message()));
    }
}
