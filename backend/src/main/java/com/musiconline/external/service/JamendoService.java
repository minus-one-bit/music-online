package com.musiconline.external.service;

import com.musiconline.common.cache.CacheService;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.config.JamendoProperties;
import com.musiconline.external.client.JamendoClient;
import com.musiconline.external.dto.ExternalSearchResult;
import com.musiconline.external.dto.ExternalTrack;
import com.musiconline.external.dto.JamendoStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jamendo 搜索服务：Redis 缓存优先，Redis 不可用时退到进程内缓存，
 * 避免频繁消耗 Jamendo 配额。
 */
@Service
@RequiredArgsConstructor
public class JamendoService {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final int MAX_LOCAL_ENTRIES = 200;

    private final JamendoProperties properties;
    private final JamendoClient client;
    private final CacheService cacheService;
    private final Map<String, LocalEntry> localCache = new ConcurrentHashMap<>();

    public List<ExternalTrack> search(String query, int limit) {
        if (!properties.configured()) {
            throw new BusinessException(ErrorCode.EXTERNAL_UNAVAILABLE,
                    "Jamendo 尚未配置 client_id");
        }

        String normalized = query == null ? "" : query.trim();
        if (normalized.isEmpty()) {
            throw BusinessException.badRequest("请输入搜索关键词");
        }
        if (normalized.length() > 100) {
            throw BusinessException.badRequest("搜索关键词不能超过 100 个字符");
        }

        int safeLimit = Math.min(Math.max(limit, 1), Math.min(properties.limit(), 50));
        String key = cacheKey(normalized, safeLimit);

        Optional<ExternalSearchResult> cached = cacheService.get(key, ExternalSearchResult.class);
        if (cached.isPresent()) {
            return cached.get().items();
        }

        LocalEntry local = localCache.get(key);
        if (local != null && local.expiresAt().isAfter(Instant.now())) {
            return local.result().items();
        }

        List<ExternalTrack> items = client.search(normalized, safeLimit);
        ExternalSearchResult result = new ExternalSearchResult(items, normalized, "jamendo");

        cacheService.put(key, result, CACHE_TTL);
        localCache.put(key, new LocalEntry(result, Instant.now().plus(CACHE_TTL)));
        pruneLocalCache();
        return items;
    }

    public JamendoStatus status() {
        return new JamendoStatus(properties.configured(), "jamendo");
    }

    private String cacheKey(String query, int limit) {
        return "cache:jamendo:" + limit + ":" + query.toLowerCase(Locale.ROOT);
    }

    private void pruneLocalCache() {
        if (localCache.size() <= MAX_LOCAL_ENTRIES) {
            return;
        }
        Instant now = Instant.now();
        localCache.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
        if (localCache.size() > MAX_LOCAL_ENTRIES) {
            localCache.keySet().stream()
                    .limit(localCache.size() - MAX_LOCAL_ENTRIES)
                    .toList()
                    .forEach(localCache::remove);
        }
    }

    private record LocalEntry(ExternalSearchResult result, Instant expiresAt) {
    }
}
