package com.musiconline.catalog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.dto.TrackRequest;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.entity.Artist;
import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.AlbumMapper;
import com.musiconline.catalog.mapper.ArtistMapper;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.cache.CacheService;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.history.entity.PlayHistory;
import com.musiconline.history.mapper.PlayHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrackService {

    private static final String TRACK_CACHE_PREFIX = "cache:track:";

    private final TrackMapper trackMapper;
    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final PlayHistoryMapper playHistoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final CacheService cacheService;

    public PageResponse<TrackView> list(TrackQuery query) {
        Page<TrackView> page = new Page<>(query.safePage(), query.safeSize());
        IPage<TrackView> result = trackMapper.selectTrackPage(page, query);
        return PageResponse.of(result.getRecords(), result.getTotal(),
                query.safePage(), query.safeSize());
    }

    public TrackView get(Long id) {
        String key = TRACK_CACHE_PREFIX + id;
        Optional<TrackView> cached = cacheService.get(key, TrackView.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        TrackView view = trackMapper.selectTrackViewById(id);
        if (view == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
        cacheService.put(key, view, Duration.ofMinutes(10));
        return view;
    }

    @Transactional
    public void recordPlay(Long trackId, Long userId) {
        Track track = trackMapper.selectById(trackId);
        if (track == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
        trackMapper.update(null, new LambdaUpdateWrapper<Track>()
                .eq(Track::getId, trackId)
                .setSql("play_count = play_count + 1"));

        if (userId != null) {
            PlayHistory history = new PlayHistory();
            history.setUserId(userId);
            history.setTrackId(trackId);
            history.setPlayedAt(LocalDateTime.now());
            playHistoryMapper.insert(history);
        }
        cacheService.evict(TRACK_CACHE_PREFIX + trackId);
    }

    public List<String> genres() {
        QueryWrapper<Track> wrapper = new QueryWrapper<Track>()
                .select("DISTINCT genre")
                .isNotNull("genre")
                .ne("genre", "")
                .orderByAsc("genre");
        return trackMapper.selectObjs(wrapper).stream()
                .map(String::valueOf)
                .toList();
    }

    @Transactional
    public TrackView create(TrackRequest request) {
        requireArtist(request.artistId());
        requireAlbum(request.albumId());
        Track track = new Track();
        apply(track, request);
        track.setPlayCount(0L);
        track.setCreatedAt(LocalDateTime.now());
        trackMapper.insert(track);
        return get(track.getId());
    }

    @Transactional
    public TrackView update(Long id, TrackRequest request) {
        Track track = trackMapper.selectById(id);
        if (track == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
        requireArtist(request.artistId());
        requireAlbum(request.albumId());
        apply(track, request);
        trackMapper.updateById(track);
        cacheService.evict(TRACK_CACHE_PREFIX + id);
        return get(id);
    }

    @Transactional
    public void delete(Long id) {
        // favorite 是多态关联，没有外键，需要手动清理
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getTargetType, "TRACK")
                .eq(Favorite::getTargetId, id));
        if (trackMapper.deleteById(id) == 0) {
            throw BusinessException.notFound("歌曲不存在");
        }
        cacheService.evict(TRACK_CACHE_PREFIX + id);
    }

    private void apply(Track track, TrackRequest request) {
        track.setAlbumId(request.albumId());
        track.setArtistId(request.artistId());
        track.setTitle(request.title().trim());
        track.setGenre(request.genre());
        track.setDurationSeconds(request.durationSeconds());
        track.setAudioPath(request.audioUrl());
        track.setCoverPath(request.coverUrl());
    }

    private void requireArtist(Long artistId) {
        Artist artist = artistMapper.selectById(artistId);
        if (artist == null) {
            throw BusinessException.badRequest("歌手不存在");
        }
    }

    private void requireAlbum(Long albumId) {
        if (albumId == null) {
            return;
        }
        Album album = albumMapper.selectById(albumId);
        if (album == null) {
            throw BusinessException.badRequest("专辑不存在");
        }
    }
}
