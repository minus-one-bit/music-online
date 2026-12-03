package com.musiconline.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("track")
public class Track {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long albumId;
    private Long artistId;
    private String title;
    private String genre;
    private Integer durationSeconds;
    private String audioPath;
    private String coverPath;
    private Long playCount;
    private LocalDateTime createdAt;
}
