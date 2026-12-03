package com.musiconline.catalog.dto;

import com.musiconline.catalog.entity.Album;

import java.util.List;

public record AlbumDetail(Album album, String artistName, List<TrackView> tracks) {
}
