package com.musiconline.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        Path root,
        String publicPrefix,
        DataSize maxAudioSize,
        DataSize maxImageSize,
        String type
) {

    public StorageProperties {
        if (type == null || type.isBlank()) {
            type = "local";
        }
    }
}
