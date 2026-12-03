package com.musiconline.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("artist")
public class Artist {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String bio;
    private String avatarPath;
    private LocalDateTime createdAt;
}
