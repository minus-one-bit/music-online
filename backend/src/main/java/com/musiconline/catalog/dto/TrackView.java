package com.musiconline.catalog.dto;

import lombok.Data;

@Data
public class TrackView {
    private Long id;
    private String title;
    private String genre;
    private Integer durationSeconds;
    private String audioUrl;
    private String coverUrl;
    private Long playCount;
    private Long artistId;
    private String artistName;
    private Long albumId;
    private String albumTitle;
}
