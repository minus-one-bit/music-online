package com.musiconline.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.catalog.dto.TrackQuery;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.catalog.entity.Track;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TrackMapper extends BaseMapper<Track> {

    IPage<TrackView> selectTrackPage(Page<TrackView> page, @Param("q") TrackQuery query);

    TrackView selectTrackViewById(@Param("id") Long id);

    List<TrackView> selectTracksByPlaylist(@Param("playlistId") Long playlistId);

    List<TrackView> selectTracksByIds(@Param("ids") List<Long> ids);
}
