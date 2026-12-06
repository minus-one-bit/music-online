package com.musiconline.assistant.dto;

public record AssistantResponse(
        boolean configured,
        String answer
) {
}
