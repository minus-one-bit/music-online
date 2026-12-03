package com.musiconline.favorite.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musiconline.catalog.dto.TrackView;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.playlist.dto.PlaylistView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    List<TrackView> selectFavoriteTracks(@Param("userId") Long userId);

    List<PlaylistView> selectFavoritePlaylists(@Param("userId") Long userId);
}
