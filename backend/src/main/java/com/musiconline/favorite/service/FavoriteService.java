package com.musiconline.favorite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.playlist.mapper.PlaylistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    public static final String TRACK = "TRACK";
    public static final String PLAYLIST = "PLAYLIST";

    private final FavoriteMapper favoriteMapper;
    private final TrackMapper trackMapper;
    private final PlaylistMapper playlistMapper;

    public List<TrackView> favoriteTracks(Long userId) {
        return favoriteMapper.selectFavoriteTracks(userId);
    }

    public List<PlaylistView> favoritePlaylists(Long userId) {
        return favoriteMapper.selectFavoritePlaylists(userId);
    }

    @Transactional
    public void collect(Long userId, String targetType, Long targetId) {
        String type = normalizeType(targetType);
        requireTarget(type, targetId);

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(targetId);
        favorite.setCreatedAt(LocalDateTime.now());
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException ex) {
            throw BusinessException.conflict("已经收藏过了");
        }
    }

    @Transactional
    public void cancel(Long userId, String targetType, Long targetId) {
        String type = normalizeType(targetType);
        int deleted = favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId));
        if (deleted == 0) {
            throw BusinessException.notFound("尚未收藏");
        }
    }

    public boolean isFavorited(Long userId, String targetType, Long targetId) {
        String type = normalizeType(targetType);
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getTargetType, type)
                .eq(Favorite::getTargetId, targetId));
        return count != null && count > 0;
    }

    private void requireTarget(String type, Long targetId) {
        if (TRACK.equals(type) && trackMapper.selectById(targetId) == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
        if (PLAYLIST.equals(type) && playlistMapper.selectById(targetId) == null) {
            throw BusinessException.notFound("歌单不存在");
        }
    }

    private String normalizeType(String targetType) {
        if (targetType == null) {
            throw BusinessException.badRequest("targetType 不能为空");
        }
        String type = targetType.trim().toUpperCase();
        if (!TRACK.equals(type) && !PLAYLIST.equals(type)) {
            throw BusinessException.badRequest("targetType 只能是 TRACK 或 PLAYLIST");
        }
        return type;
    }
}
