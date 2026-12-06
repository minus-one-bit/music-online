package com.musiconline.external.service;

import com.musiconline.common.cache.CacheService;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.config.JamendoProperties;
import com.musiconline.external.client.JamendoClient;
import com.musiconline.external.dto.ExternalSearchResult;
import com.musiconline.external.dto.ExternalTrack;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JamendoServiceTest {

    private final JamendoClient client = mock(JamendoClient.class);
    private final CacheService cacheService = mock(CacheService.class);

    private JamendoService service(String clientId) {
        return new JamendoService(
                new JamendoProperties(clientId, null, 20, Duration.ofSeconds(2)),
                client,
                cacheService
        );
    }

    private ExternalTrack track() {
        return new ExternalTrack(
                "1", "Lofi Sunset", "Test Artist", "Test Album", 180,
                "https://audio.example/1.mp3", "https://img.example/1.jpg",
                "https://creativecommons.org/licenses/by/4.0/", "CC BY 4.0",
                "https://jamendo.com/track/1", "jamendo");
    }

    @Test
    @DisplayName("搜索时写入缓存，二次搜索命中本地缓存")
    void cachesSearchResults() {
        doReturn(Optional.empty()).when(cacheService)
                .get(anyString(), eq(ExternalSearchResult.class));
        when(client.search("lofi", 10)).thenReturn(List.of(track()));
        JamendoService service = service("client-id");

        List<ExternalTrack> first = service.search(" lofi ", 10);
        List<ExternalTrack> second = service.search("LOFI", 10);

        assertThat(first).hasSize(1);
        assertThat(second).hasSize(1);
        verify(client, times(1)).search("lofi", 10);
        verify(cacheService).put(anyString(), any(ExternalSearchResult.class), any(Duration.class));
    }

    @Test
    @DisplayName("空关键词被拒绝")
    void rejectsBlankQuery() {
        assertThatThrownBy(() -> service("client-id").search("   ", 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("关键词");
    }

    @Test
    @DisplayName("未配置 client_id 时在线搜索不可用")
    void rejectsUnconfiguredProvider() {
        assertThatThrownBy(() -> service("").search("lofi", 10))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("client_id");
    }

    @Test
    @DisplayName("status 返回是否已配置")
    void exposesStatus() {
        assertThat(service("client-id").status().configured()).isTrue();
        assertThat(service("").status().configured()).isFalse();
    }
}
