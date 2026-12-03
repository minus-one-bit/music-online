package com.musiconline.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单。优先写 Redis；Redis 不可用时退化为进程内缓存，
 * 保证开发环境没有 Redis 也能正常登出（多实例部署时应只依赖 Redis）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String KEY_PREFIX = "auth:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final Map<String, Instant> localFallback = new ConcurrentHashMap<>();

    public void blacklist(String jti, Duration ttl) {
        if (jti == null || ttl.isZero() || ttl.isNegative()) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(KEY_PREFIX + jti, "1", ttl);
        } catch (Exception ex) {
            log.warn("Redis unavailable while blacklisting token, using local fallback: {}", ex.getMessage());
            localFallback.put(jti, Instant.now().plus(ttl));
        }
    }

    public boolean isBlacklisted(String jti) {
        if (jti == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + jti));
        } catch (Exception ex) {
            Instant expiresAt = localFallback.get(jti);
            return expiresAt != null && expiresAt.isAfter(Instant.now());
        }
    }
}
