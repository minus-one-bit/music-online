package com.musiconline.playlist.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PlaylistView {
    private Long id;
    private String name;
    private String description;
    private String coverUrl;
    private String visibility;
    private Long ownerId;
    private String ownerName;
    private Long trackCount;
    private LocalDateTime createdAt;
}
