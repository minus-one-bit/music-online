package com.musiconline.playlist.dto;

import lombok.Data;

@Data
public class PlaylistQuery {
    private String keyword;
    private int page = 1;
    private int size = 12;

    public int safePage() {
        return Math.max(page, 1);
    }

    public int safeSize() {
        return Math.min(Math.max(size, 1), 50);
    }
}
