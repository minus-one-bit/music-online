package com.musiconline.comment.dto;

import java.time.LocalDateTime;

public record CommentView(
        Long id,
        Long trackId,
        Long userId,
        String userName,
        String avatarUrl,
        String content,
        LocalDateTime createdAt,
        boolean mine
) {
}
