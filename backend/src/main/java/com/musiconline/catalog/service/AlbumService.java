package com.musiconline.catalog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.catalog.dto.AlbumDetail;
import com.musiconline.catalog.dto.AlbumRequest;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.entity.Album;
import com.musiconline.catalog.entity.Artist;
import com.musiconline.catalog.mapper.AlbumMapper;
import com.musiconline.catalog.mapper.ArtistMapper;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AlbumService {

    private final AlbumMapper albumMapper;
    private final ArtistMapper artistMapper;
    private final TrackMapper trackMapper;

    public PageResponse<Album> list(Long artistId, String keyword, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 100);
        LambdaQueryWrapper<Album> wrapper = new LambdaQueryWrapper<Album>()
                .eq(artistId != null, Album::getArtistId, artistId)
                .like(StringUtils.hasText(keyword), Album::getTitle, keyword)
                .orderByDesc(Album::getReleaseDate)
                .orderByDesc(Album::getId);
        Page<Album> result = albumMapper.selectPage(new Page<>(safePage, safeSize), wrapper);
        return PageResponse.of(result.getRecords(), result.getTotal(), safePage, safeSize);
    }

    public AlbumDetail get(Long id) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw BusinessException.notFound("专辑不存在");
        }
        Artist artist = artistMapper.selectById(album.getArtistId());
        TrackQuery query = new TrackQuery();
        query.setAlbumId(id);
        query.setSize(100);
        return new AlbumDetail(album, artist == null ? null : artist.getName(),
                trackMapper.selectTrackPage(new Page<>(1, 100), query).getRecords());
    }

    @Transactional
    public Album create(AlbumRequest request) {
        requireArtist(request.artistId());
        Album album = new Album();
        apply(album, request);
        album.setCreatedAt(LocalDateTime.now());
        albumMapper.insert(album);
        return album;
    }

    @Transactional
    public Album update(Long id, AlbumRequest request) {
        Album album = albumMapper.selectById(id);
        if (album == null) {
            throw BusinessException.notFound("专辑不存在");
        }
        requireArtist(request.artistId());
        apply(album, request);
        albumMapper.updateById(album);
        return album;
    }

    @Transactional
    public void delete(Long id) {
        if (albumMapper.deleteById(id) == 0) {
            throw BusinessException.notFound("专辑不存在");
        }
    }

    private void apply(Album album, AlbumRequest request) {
        album.setArtistId(request.artistId());
        album.setTitle(request.title().trim());
        album.setCoverPath(request.coverUrl());
        album.setReleaseDate(request.releaseDate());
        album.setDescription(request.description());
    }

    private void requireArtist(Long artistId) {
        if (artistMapper.selectById(artistId) == null) {
            throw BusinessException.badRequest("歌手不存在");
        }
    }
}
