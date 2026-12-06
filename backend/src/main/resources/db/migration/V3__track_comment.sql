-- 歌曲评论。flat 结构，删除歌曲或用户时级联清理。
CREATE TABLE track_comment (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    track_id   BIGINT       NOT NULL,
    user_id    BIGINT       NOT NULL,
    content    VARCHAR(500) NOT NULL,
    created_at DATETIME     NOT NULL,
    updated_at DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_track_comment_track_time (track_id, created_at),
    KEY idx_track_comment_user (user_id),
    CONSTRAINT fk_comment_track FOREIGN KEY (track_id) REFERENCES track (id) ON DELETE CASCADE,
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
