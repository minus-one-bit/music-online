package com.musiconline.recommendation.service;

import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.history.mapper.PlayHistoryMapper;
import com.musiconline.recommendation.dto.RecommendationView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private TrackMapper trackMapper;
    @Mock
    private FavoriteMapper favoriteMapper;
    @Mock
    private PlayHistoryMapper playHistoryMapper;

    @InjectMocks
    private RecommendationService recommendationService;

    private Track track(Long id) {
        Track track = new Track();
        track.setId(id);
        return track;
    }

    private TrackView view(Long id, String genre) {
        TrackView view = new TrackView();
        view.setId(id);
        view.setGenre(genre);
        view.setTitle("Track " + id);
        return view;
    }

    @Test
    @DisplayName("未登录时回退到全站热门")
    void anonymousFallsBackToHot() {
        when(trackMapper.selectList(any())).thenReturn(List.of(track(1L), track(2L)));
        when(trackMapper.selectTracksByIds(any())).thenReturn(List.of(
                view(1L, "Pop"), view(2L, "Jazz")));

        RecommendationView result = recommendationService.recommend(null, 5);

        assertThat(result.personalized()).isFalse();
        assertThat(result.items()).hasSize(2);
        assertThat(result.reason()).isEqualTo("全站热门");
    }

    @Test
    @DisplayName("根据收藏风格推荐同风格热门曲目")
    void recommendsByFavoriteGenre() {
        when(favoriteMapper.selectFavoriteTracks(2L)).thenReturn(List.of(view(10L, "Jazz")));
        when(playHistoryMapper.selectRecentTracks(2L, 30)).thenReturn(List.of());
        when(trackMapper.selectList(any())).thenReturn(List.of(
                track(11L), track(12L), track(13L), track(14L), track(15L)));
        when(trackMapper.selectTracksByIds(any())).thenReturn(List.of(
                view(11L, "Jazz"), view(12L, "Jazz"), view(13L, "Jazz"),
                view(14L, "Jazz"), view(15L, "Jazz")));

        RecommendationView result = recommendationService.recommend(2L, 5);

        assertThat(result.personalized()).isTrue();
        assertThat(result.items()).hasSize(5);
        assertThat(result.reason()).contains("收藏");
    }

    @Test
    @DisplayName("没有收藏与历史时回退到热门")
    void coldStartFallsBackToHot() {
        when(favoriteMapper.selectFavoriteTracks(3L)).thenReturn(List.of());
        when(playHistoryMapper.selectRecentTracks(3L, 30)).thenReturn(List.of());
        when(trackMapper.selectList(any())).thenReturn(List.of(track(1L)));
        when(trackMapper.selectTracksByIds(any())).thenReturn(List.of(view(1L, "Pop")));

        RecommendationView result = recommendationService.recommend(3L, 5);

        assertThat(result.personalized()).isFalse();
        assertThat(result.items()).hasSize(1);
    }
}
