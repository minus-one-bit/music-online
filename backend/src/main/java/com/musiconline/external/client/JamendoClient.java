package com.musiconline.external.client;

import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.config.JamendoProperties;
import com.musiconline.external.dto.ExternalTrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Jamendo API v3.0 的轻量客户端。只查询可在线播放的曲目，
 * 音频始终由 Jamendo 提供，不在本服务落盘或转发。
 */
@Slf4j
@Component
public class JamendoClient {

    private static final Pattern LICENSE_PATTERN =
            Pattern.compile("licenses/([a-z-]+)/([0-9.]+)");

    private final JamendoProperties properties;
    private final RestClient restClient;

    public JamendoClient(JamendoProperties properties, RestClient restClient) {
        this.properties = properties;
        this.restClient = restClient;
    }

    public List<ExternalTrack> search(String query, int limit) {
        if (!properties.configured()) {
            throw new BusinessException(ErrorCode.EXTERNAL_UNAVAILABLE,
                    "Jamendo 尚未配置 client_id");
        }

        JamendoSearchResponse response;
        try {
            response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/tracks/")
                            .queryParam("client_id", properties.clientId())
                            .queryParam("format", "json")
                            .queryParam("limit", limit)
                            .queryParam("search", query)
                            .queryParam("type", "single albumtrack")
                            .queryParam("audioformat", "mp32")
                            .queryParam("imagesize", "300")
                            .queryParam("order", "popularity_total")
                            .build())
                    .retrieve()
                    .body(JamendoSearchResponse.class);
        } catch (RestClientException ex) {
            log.warn("Jamendo request failed: {}", ex.getMessage());
            throw new BusinessException(ErrorCode.EXTERNAL_UNAVAILABLE,
                    "Jamendo 暂时不可用，请稍后再试");
        }

        if (response == null || response.headers() == null
                || !"success".equalsIgnoreCase(response.headers().status())) {
            String detail = response == null || response.headers() == null
                    ? "empty response"
                    : response.headers().errorMessage();
            log.warn("Jamendo API returned an error: {}", detail);
            throw new BusinessException(ErrorCode.EXTERNAL_UNAVAILABLE,
                    "Jamendo 返回错误，请检查 client_id 是否有效");
        }

        if (response.results() == null) {
            return List.of();
        }

        return response.results().stream()
                .filter(item -> StringUtils.hasText(item.audio()))
                .map(this::toExternalTrack)
                .toList();
    }

    private ExternalTrack toExternalTrack(JamendoSearchResponse.Item item) {
        String cover = StringUtils.hasText(item.albumImage()) ? item.albumImage() : item.image();
        String sourceUrl = StringUtils.hasText(item.shareUrl()) ? item.shareUrl() : item.shortUrl();
        return new ExternalTrack(
                item.id(),
                item.name(),
                item.artistName(),
                item.albumName(),
                item.duration() == null ? 0 : item.duration(),
                item.audio(),
                cover,
                item.licenseUrl(),
                licenseLabel(item.licenseUrl()),
                sourceUrl,
                "jamendo"
        );
    }

    private String licenseLabel(String licenseUrl) {
        if (!StringUtils.hasText(licenseUrl)) {
            return "Jamendo";
        }
        Matcher matcher = LICENSE_PATTERN.matcher(licenseUrl);
        if (matcher.find()) {
            return "CC " + matcher.group(1).toUpperCase(Locale.ROOT) + " " + matcher.group(2);
        }
        return "Creative Commons";
    }
}
