package com.musiconline;

import com.musiconline.config.CorsProperties;
import com.musiconline.config.JwtProperties;
import com.musiconline.config.SeedProperties;
import com.musiconline.config.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        JwtProperties.class,
        StorageProperties.class,
        CorsProperties.class,
        SeedProperties.class
})
public class MusicOnlineApplication {

    public static void main(String[] args) {
        SpringApplication.run(MusicOnlineApplication.class, args);
    }
}
