package com.musiconline.catalog.dto;

import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.entity.Artist;

import java.util.List;

public record ArtistDetail(Artist artist, List<Album> albums, List<TrackView> tracks) {
}
