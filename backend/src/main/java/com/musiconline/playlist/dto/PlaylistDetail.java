package com.musiconline.playlist.dto;

import com.musiconline.catalog.dto.TrackView;

import java.util.List;

public record PlaylistDetail(PlaylistView playlist, List<TrackView> tracks) {
}
