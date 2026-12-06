package com.musiconline.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Jamendo 外部曲库配置。clientId 为空时在线曲库功能自动禁用，
 * 不影响本地曲库与其余功能。
 */
@ConfigurationProperties(prefix = "app.jamendo")
public record JamendoProperties(
        String clientId,
        String baseUrl,
        Integer limit,
        Duration timeout
) {

    public JamendoProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.jamendo.com/v3.0";
        }
        if (limit == null || limit < 1) {
            limit = 20;
        }
        if (limit > 50) {
            limit = 50;
        }
        if (timeout == null) {
            timeout = Duration.ofSeconds(5);
        }
    }

    public boolean configured() {
        return clientId != null && !clientId.isBlank();
    }
}
