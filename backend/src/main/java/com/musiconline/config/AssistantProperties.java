package com.musiconline.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.assistant")
public record AssistantProperties(
        String apiKey
) {

    public boolean configured() {
        return apiKey != null && !apiKey.isBlank();
    }
}
