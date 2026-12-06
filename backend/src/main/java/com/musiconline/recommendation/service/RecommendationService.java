package com.musiconline.recommendation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.history.mapper.PlayHistoryMapper;
import com.musiconline.recommendation.dto.RecommendationView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 轻量推荐：基于收藏与历史曲目的风格偏好，优先推荐同风格热门曲目；
 * 冷启动或未登录时回退到全站热门。不依赖外部模型。
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private static final int MAX_LIMIT = 20;
    private static final int TOP_GENRES = 3;

    private final TrackMapper trackMapper;
    private final FavoriteMapper favoriteMapper;
    private final PlayHistoryMapper playHistoryMapper;

    public RecommendationView recommend(Long userId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);

        if (userId == null) {
            return new RecommendationView(hot(safeLimit, Set.of()), false, "全站热门");
        }

        List<TrackView> favorites = favoriteMapper.selectFavoriteTracks(userId);
        List<TrackView> recent = playHistoryMapper.selectRecentTracks(userId, 30);
        Set<Long> excluded = new LinkedHashSet<>();
        favorites.forEach(track -> excluded.add(track.getId()));
        recent.forEach(track -> excluded.add(track.getId()));

        List<String> topGenres = topGenres(favorites, recent);
        if (topGenres.isEmpty()) {
            return new RecommendationView(hot(safeLimit, excluded), false, "全站热门");
        }

        List<Track> candidates = trackMapper.selectList(new LambdaQueryWrapper<Track>()
                .in(Track::getGenre, topGenres)
                .notIn(!excluded.isEmpty(), Track::getId, excluded)
                .orderByDesc(Track::getPlayCount)
                .last("LIMIT " + safeLimit));

        Set<Long> ids = candidates.stream()
                .map(Track::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (ids.size() < safeLimit) {
            Set<Long> fillExcluded = new LinkedHashSet<>(excluded);
            fillExcluded.addAll(ids);
            hot(safeLimit - ids.size(), fillExcluded).forEach(view -> ids.add(view.getId()));
        }

        if (ids.isEmpty()) {
            return new RecommendationView(List.of(), true, "根据你的收藏与播放记录");
        }

        List<TrackView> views = trackMapper.selectTracksByIds(new ArrayList<>(ids));
        return new RecommendationView(views, true, "根据你的收藏与播放记录");
    }

    private List<TrackView> hot(int limit, Set<Long> excluded) {
        if (limit <= 0) {
            return List.of();
        }
        List<Track> tracks = trackMapper.selectList(new LambdaQueryWrapper<Track>()
                .notIn(!excluded.isEmpty(), Track::getId, excluded)
                .orderByDesc(Track::getPlayCount)
                .last("LIMIT " + limit));
        if (tracks.isEmpty()) {
            return List.of();
        }
        List<Long> ids = tracks.stream().map(Track::getId).toList();
        return trackMapper.selectTracksByIds(ids);
    }

    private List<String> topGenres(List<TrackView> favorites, List<TrackView> recent) {
        Map<String, Long> counts = new HashMap<>();
        for (TrackView track : favorites) {
            addGenre(counts, track.getGenre());
        }
        for (TrackView track : recent) {
            addGenre(counts, track.getGenre());
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(TOP_GENRES)
                .map(Map.Entry::getKey)
                .toList();
    }

    private void addGenre(Map<String, Long> counts, String genre) {
        if (genre != null && !genre.isBlank()) {
            counts.merge(genre, 1L, Long::sum);
        }
    }
}
