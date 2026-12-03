package com.musiconline.security;

import com.musiconline.config.JwtProperties;
import com.musiconline.user.entity.AppUser;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "01234567890123456789012345678901";

    private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, Duration.ofHours(2)));

    private AppUser user() {
        AppUser user = new AppUser();
        user.setId(7L);
        user.setUsername("demo");
        user.setEmail("demo@music.local");
        user.setRole("USER");
        return user;
    }

    @Test
    @DisplayName("生成的 token 可解析出用户与角色")
    void generateAndParse() {
        String token = jwtService.generate(user());

        JwtService.JwtClaims claims = jwtService.parse(token);

        assertThat(claims.userId()).isEqualTo(7L);
        assertThat(claims.username()).isEqualTo("demo");
        assertThat(claims.role()).isEqualTo("USER");
        assertThat(claims.jti()).isNotBlank();
        assertThat(jwtService.remainingTtl(claims)).isPositive();
    }

    @Test
    @DisplayName("被篡改的 token 会被拒绝")
    void tamperedTokenIsRejected() {
        String token = jwtService.generate(user());
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThatThrownBy(() -> jwtService.parse(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("过短的密钥直接拒绝启动")
    void shortSecretIsRejected() {
        assertThatThrownBy(() -> new JwtService(new JwtProperties("short", Duration.ofHours(1))))
                .isInstanceOf(IllegalStateException.class);
    }
}
