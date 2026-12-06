package com.musiconline.assistant.dto;

public record AssistantStatus(
        boolean configured,
        String provider
) {
}
