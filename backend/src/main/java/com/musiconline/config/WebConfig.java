package com.musiconline.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final StorageProperties storageProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = storageProperties.root().toAbsolutePath().normalize();
        registry.addResourceHandler(storageProperties.publicPrefix() + "/**")
                .addResourceLocations(root.toUri().toString())
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic());

        registry.addResourceHandler("/media/seed/**")
                .addResourceLocations("classpath:/seed/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic());
    }
}
