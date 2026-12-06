package com.musiconline.external.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JamendoSearchResponse(
        Headers headers,
        List<Item> results
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Headers(
            String status,
            Integer code,
            @JsonProperty("error_message") String errorMessage
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            String id,
            String name,
            Integer duration,
            @JsonProperty("artist_name") String artistName,
            @JsonProperty("album_name") String albumName,
            @JsonProperty("license_ccurl") String licenseUrl,
            @JsonProperty("album_image") String albumImage,
            String image,
            String audio,
            @JsonProperty("shorturl") String shortUrl,
            @JsonProperty("shareurl") String shareUrl
    ) {
    }
}
