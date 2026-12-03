package com.musiconline.playlist.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.api.PageResponse;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.common.exception.ErrorCode;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.playlist.dto.AddTrackRequest;
import com.musiconline.playlist.dto.PlaylistDetail;
import com.musiconline.playlist.dto.PlaylistQuery;
import com.musiconline.playlist.dto.PlaylistRequest;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.playlist.dto.ReorderRequest;
import com.musiconline.playlist.entity.Playlist;
import com.musiconline.playlist.entity.PlaylistTrack;
import com.musiconline.playlist.mapper.PlaylistMapper;
import com.musiconline.playlist.mapper.PlaylistTrackMapper;
import com.musiconline.security.AuthUser;
import com.musiconline.user.Roles;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private static final String PUBLIC = "PUBLIC";
    private static final String PRIVATE = "PRIVATE";

    private final PlaylistMapper playlistMapper;
    private final PlaylistTrackMapper playlistTrackMapper;
    private final TrackMapper trackMapper;
    private final FavoriteMapper favoriteMapper;

    public PageResponse<PlaylistView> list(PlaylistQuery query, Long ownerId) {
        Page<PlaylistView> page = new Page<>(query.safePage(), query.safeSize());
        IPage<PlaylistView> result = playlistMapper.selectPlaylistPage(page, query, ownerId);
        return PageResponse.of(result.getRecords(), result.getTotal(),
                query.safePage(), query.safeSize());
    }

    public PlaylistDetail get(Long id, AuthUser current) {
        PlaylistView view = playlistMapper.selectPlaylistViewById(id);
        if (view == null) {
            throw BusinessException.notFound("歌单不存在");
        }
        if (PRIVATE.equals(view.getVisibility()) && !canManage(view.getOwnerId(), current)) {
            throw BusinessException.notFound("歌单不存在");
        }
        List<TrackView> tracks = trackMapper.selectTracksByPlaylist(id);
        return new PlaylistDetail(view, tracks);
    }

    @Transactional
    public PlaylistDetail create(Long ownerId, PlaylistRequest request) {
        Playlist playlist = new Playlist();
        playlist.setOwnerId(ownerId);
        apply(playlist, request);
        playlist.setCreatedAt(LocalDateTime.now());
        playlist.setUpdatedAt(LocalDateTime.now());
        playlistMapper.insert(playlist);
        AuthUser owner = new AuthUser(ownerId, null, null, null, Roles.USER, true);
        return get(playlist.getId(), owner);
    }

    @Transactional
    public PlaylistDetail update(Long id, AuthUser current, PlaylistRequest request) {
        Playlist playlist = requirePlaylist(id);
        requireManage(playlist, current);
        apply(playlist, request);
        playlist.setUpdatedAt(LocalDateTime.now());
        playlistMapper.updateById(playlist);
        return get(id, current);
    }

    @Transactional
    public void delete(Long id, AuthUser current) {
        Playlist playlist = requirePlaylist(id);
        requireManage(playlist, current);
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getTargetType, "PLAYLIST")
                .eq(Favorite::getTargetId, id));
        playlistMapper.deleteById(id);
    }

    @Transactional
    public void addTrack(Long playlistId, AuthUser current, AddTrackRequest request) {
        Playlist playlist = requirePlaylist(playlistId);
        requireManage(playlist, current);
        if (trackMapper.selectById(request.trackId()) == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
        Long existing = playlistTrackMapper.selectCount(new LambdaQueryWrapper<PlaylistTrack>()
                .eq(PlaylistTrack::getPlaylistId, playlistId)
                .eq(PlaylistTrack::getTrackId, request.trackId()));
        if (existing != null && existing > 0) {
            throw BusinessException.conflict("歌曲已在歌单中");
        }

        PlaylistTrack last = playlistTrackMapper.selectOne(new LambdaQueryWrapper<PlaylistTrack>()
                .eq(PlaylistTrack::getPlaylistId, playlistId)
                .orderByDesc(PlaylistTrack::getPosition)
                .last("LIMIT 1"));
        PlaylistTrack row = new PlaylistTrack();
        row.setPlaylistId(playlistId);
        row.setTrackId(request.trackId());
        row.setPosition(last == null ? 0 : last.getPosition() + 1);
        row.setAddedAt(LocalDateTime.now());
        try {
            playlistTrackMapper.insert(row);
        } catch (DuplicateKeyException ex) {
            throw BusinessException.conflict("歌曲已在歌单中");
        }
        touch(playlistId);
    }

    @Transactional
    public void removeTrack(Long playlistId, AuthUser current, Long trackId) {
        Playlist playlist = requirePlaylist(playlistId);
        requireManage(playlist, current);
        int deleted = playlistTrackMapper.delete(new LambdaQueryWrapper<PlaylistTrack>()
                .eq(PlaylistTrack::getPlaylistId, playlistId)
                .eq(PlaylistTrack::getTrackId, trackId));
        if (deleted == 0) {
            throw BusinessException.notFound("歌曲不在该歌单中");
        }
        touch(playlistId);
    }

    @Transactional
    public void reorder(Long playlistId, AuthUser current, ReorderRequest request) {
        Playlist playlist = requirePlaylist(playlistId);
        requireManage(playlist, current);
        List<PlaylistTrack> rows = playlistTrackMapper.selectList(new LambdaQueryWrapper<PlaylistTrack>()
                .eq(PlaylistTrack::getPlaylistId, playlistId));
        Map<Long, PlaylistTrack> byTrackId = rows.stream()
                .collect(Collectors.toMap(PlaylistTrack::getTrackId, Function.identity()));

        int position = 0;
        for (Long trackId : request.trackIds()) {
            PlaylistTrack row = byTrackId.get(trackId);
            if (row == null) {
                throw BusinessException.badRequest("歌曲 " + trackId + " 不在该歌单中");
            }
            row.setPosition(position++);
            playlistTrackMapper.updateById(row);
        }
        touch(playlistId);
    }

    private Playlist requirePlaylist(Long id) {
        Playlist playlist = playlistMapper.selectById(id);
        if (playlist == null) {
            throw BusinessException.notFound("歌单不存在");
        }
        return playlist;
    }

    private void requireManage(Playlist playlist, AuthUser current) {
        if (!canManage(playlist.getOwnerId(), current)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能操作自己的歌单");
        }
    }

    private boolean canManage(Long ownerId, AuthUser current) {
        return current != null
                && (current.getId().equals(ownerId) || Roles.ADMIN.equals(current.getRole()));
    }

    private void apply(Playlist playlist, PlaylistRequest request) {
        playlist.setName(request.name().trim());
        playlist.setDescription(request.description());
        playlist.setCoverPath(request.coverUrl());
        playlist.setVisibility(request.visibility() == null || request.visibility().isBlank()
                ? PUBLIC : request.visibility());
    }

    private void touch(Long playlistId) {
        Playlist playlist = playlistMapper.selectById(playlistId);
        if (playlist != null) {
            playlist.setUpdatedAt(LocalDateTime.now());
            playlistMapper.updateById(playlist);
        }
    }
}
