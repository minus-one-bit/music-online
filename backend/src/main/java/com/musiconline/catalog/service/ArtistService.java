package com.musiconline.catalog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.catalog.dto.ArtistDetail;
import com.musiconline.catalog.dto.ArtistRequest;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.entity.Artist;
import com.musiconline.catalog.mapper.AlbumMapper;
import com.musiconline.catalog.mapper.ArtistMapper;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.catalog.entity.Track;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistMapper artistMapper;
    private final AlbumMapper albumMapper;
    private final TrackMapper trackMapper;
    private final FavoriteMapper favoriteMapper;

    public PageResponse<Artist> list(String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<Artist> wrapper = new LambdaQueryWrapper<Artist>()
                .like(StringUtils.hasText(keyword), Artist::getName, keyword)
                .orderByAsc(Artist::getName);
        Page<Artist> result = artistMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        return PageResponse.of(result.getRecords(), result.getTotal(), safePage, safeSize);
    }

    public ArtistDetail get(Long id) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw BusinessException.notFound("歌手不存在");
        }
        List<Album> albums = albumMapper.selectList(new LambdaQueryWrapper<Album>()
                .eq(Album::getArtistId, id)
                .orderByDesc(Album::getReleaseDate));
        TrackQuery query = new TrackQuery();
        query.setArtistId(id);
        query.setSize(50);
        return new ArtistDetail(artist, albums,
                trackMapper.selectTrackPage(new Page<>(1, 50), query).getRecords());
    }

    @Transactional
    public Artist create(ArtistRequest request) {
        Artist artist = new Artist();
        artist.setName(request.name().trim());
        artist.setBio(request.bio());
        artist.setAvatarPath(request.avatarUrl());
        artist.setCreatedAt(LocalDateTime.now());
        artistMapper.insert(artist);
        return artist;
    }

    @Transactional
    public Artist update(Long id, ArtistRequest request) {
        Artist artist = artistMapper.selectById(id);
        if (artist == null) {
            throw BusinessException.notFound("歌手不存在");
        }
        artist.setName(request.name().trim());
        artist.setBio(request.bio());
        artist.setAvatarPath(request.avatarUrl());
        artistMapper.updateById(artist);
        return artist;
    }

    @Transactional
    public void delete(Long id) {
        List<Long> trackIds = trackMapper.selectList(new LambdaQueryWrapper<Track>()
                        .select(Track::getId)
                        .eq(Track::getArtistId, id))
                .stream().map(Track::getId).toList();
        if (!trackIds.isEmpty()) {
            favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getTargetType, "TRACK")
                    .in(Favorite::getTargetId, trackIds));
        }
        if (artistMapper.deleteById(id) == 0) {
            throw BusinessException.notFound("歌手不存在");
        }
    }
}
