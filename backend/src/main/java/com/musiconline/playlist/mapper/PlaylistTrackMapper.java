package com.musiconline.playlist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musiconline.playlist.entity.PlaylistTrack;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlaylistTrackMapper extends BaseMapper<PlaylistTrack> {
}
