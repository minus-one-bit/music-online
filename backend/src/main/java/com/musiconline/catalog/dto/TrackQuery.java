package com.musiconline.catalog.dto;

import lombok.Data;

@Data
public class TrackQuery {
    private String keyword;
    private String genre;
    private Long artistId;
    private Long albumId;
    private String sort = "latest";
    private int page = 1;
    private int size = 20;

    public int safePage() {
        return Math.max(page, 1);
    }

    public int safeSize() {
        return Math.min(Math.max(size, 1), 100);
    }

    public boolean hotFirst() {
        return "hot".equalsIgnoreCase(sort);
    }
}
