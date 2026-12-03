package com.musiconline.admin.controller;

import com.musiconline.admin.dto.AdminStats;
import com.musiconline.catalog.dto.AlbumRequest;
import com.musiconline.catalog.dto.ArtistRequest;
import com.musiconline.catalog.dto.TrackRequest;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.entity.Artist;
import com.musiconline.catalog.mapper.AlbumMapper;
import com.musiconline.catalog.mapper.ArtistMapper;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.catalog.service.AlbumService;
import com.musiconline.catalog.service.ArtistService;
import com.musiconline.catalog.service.TrackService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.playlist.mapper.PlaylistMapper;
import com.musiconline.user.mapper.AppUserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminCatalogController {

    private final ArtistService artistService;
    private final AlbumService albumService;
    private final TrackService trackService;
    private final AppUserMapper userMapper;
    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final TrackMapper trackMapper;
    private final PlaylistMapper playlistMapper;

    @GetMapping("/stats")
    public ApiResponse<AdminStats> stats() {
        return ApiResponse.ok(new AdminStats(
                userMapper.selectCount(null),
                artistMapper.selectCount(null),
                albumMapper.selectCount(null),
                trackMapper.selectCount(null),
                playlistMapper.selectCount(null)
        ));
    }

    @PostMapping("/artists")
    public ApiResponse<Artist> createArtist(@Valid @RequestBody ArtistRequest request) {
        return ApiResponse.ok("歌手已创建", artistService.create(request));
    }

    @PutMapping("/artists/{id}")
    public ApiResponse<Artist> updateArtist(@PathVariable Long id,
                                            @Valid @RequestBody ArtistRequest request) {
        return ApiResponse.ok("歌手已更新", artistService.update(id, request));
    }

    @DeleteMapping("/artists/{id}")
    public ApiResponse<Void> deleteArtist(@PathVariable Long id) {
        artistService.delete(id);
        return ApiResponse.ok("歌手已删除", null);
    }

    @PostMapping("/albums")
    public ApiResponse<Album> createAlbum(@Valid @RequestBody AlbumRequest request) {
        return ApiResponse.ok("专辑已创建", albumService.create(request));
    }

    @PutMapping("/albums/{id}")
    public ApiResponse<Album> updateAlbum(@PathVariable Long id,
                                          @Valid @RequestBody AlbumRequest request) {
        return ApiResponse.ok("专辑已更新", albumService.update(id, request));
    }

    @DeleteMapping("/albums/{id}")
    public ApiResponse<Void> deleteAlbum(@PathVariable Long id) {
        albumService.delete(id);
        return ApiResponse.ok("专辑已删除", null);
    }

    @PostMapping("/tracks")
    public ApiResponse<TrackView> createTrack(@Valid @RequestBody TrackRequest request) {
        return ApiResponse.ok("歌曲已创建", trackService.create(request));
    }

    @PutMapping("/tracks/{id}")
    public ApiResponse<TrackView> updateTrack(@PathVariable Long id,
                                              @Valid @RequestBody TrackRequest request) {
        return ApiResponse.ok("歌曲已更新", trackService.update(id, request));
    }

    @DeleteMapping("/tracks/{id}")
    public ApiResponse<Void> deleteTrack(@PathVariable Long id) {
        trackService.delete(id);
        return ApiResponse.ok("歌曲已删除", null);
    }
}
