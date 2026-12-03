package com.musiconline.playlist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musiconline.playlist.dto.PlaylistQuery;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.playlist.entity.Playlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PlaylistMapper extends BaseMapper<Playlist> {

    IPage<PlaylistView> selectPlaylistPage(Page<PlaylistView> page,
                                           @Param("q") PlaylistQuery query,
                                           @Param("ownerId") Long ownerId);

    PlaylistView selectPlaylistViewById(@Param("id") Long id);
}
