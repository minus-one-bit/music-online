package com.musiconline.playlist.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("playlist_track")
public class PlaylistTrack {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long playlistId;
    private Long trackId;
    private Integer position;
    private LocalDateTime addedAt;
}
