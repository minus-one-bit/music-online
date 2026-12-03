package com.musiconline.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("album")
public class Album {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long artistId;
    private String title;
    private String coverPath;
    private LocalDate releaseDate;
    private String description;
    private LocalDateTime createdAt;
}
