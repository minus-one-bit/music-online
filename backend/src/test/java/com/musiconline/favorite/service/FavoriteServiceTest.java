package com.musiconline.favorite.service;

import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.playlist.mapper.PlaylistMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteMapper favoriteMapper;
    @Mock
    private TrackMapper trackMapper;
    @Mock
    private PlaylistMapper playlistMapper;

    @InjectMocks
    private FavoriteService favoriteService;

    @Test
    @DisplayName("非法收藏类型被拒绝")
    void invalidTypeIsRejected() {
        assertThatThrownBy(() -> favoriteService.collect(1L, "ALBUM", 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("TRACK");
    }

    @Test
    @DisplayName("数据库唯一键冲突转为收藏冲突")
    void duplicateFavoriteIsTranslated() {
        when(trackMapper.selectById(5L)).thenReturn(new Track());
        when(favoriteMapper.insert(any(Favorite.class)))
                .thenThrow(new DuplicateKeyException("uk_favorite_target"));

        assertThatThrownBy(() -> favoriteService.collect(1L, "track", 5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已经收藏");
    }

    @Test
    @DisplayName("取消不存在的收藏返回未找到")
    void cancelMissingFavoriteIsRejected() {
        when(favoriteMapper.delete(any())).thenReturn(0);

        assertThatThrownBy(() -> favoriteService.cancel(1L, "TRACK", 5L))
                .isInstanceOf(BusinessException.class);
    }
}
