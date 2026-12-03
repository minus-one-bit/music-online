package com.musiconline.history.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.history.entity.PlayHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PlayHistoryMapper extends BaseMapper<PlayHistory> {

    List<TrackView> selectRecentTracks(@Param("userId") Long userId, @Param("limit") int limit);
}
