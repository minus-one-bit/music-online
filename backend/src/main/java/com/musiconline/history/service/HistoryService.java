package com.musiconline.history.service;

import com.musiconline.catalog.dto.TrackView;
import com.musiconline.history.mapper.PlayHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final PlayHistoryMapper playHistoryMapper;

    public List<TrackView> recent(Long userId, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        return playHistoryMapper.selectRecentTracks(userId, safeLimit);
    }
}
