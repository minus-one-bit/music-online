-- Music Online 初始表结构（原创设计）
-- 字符集统一 utf8mb4，主键使用 BIGINT AUTO_INCREMENT。

CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(32)  NOT NULL,
    email         VARCHAR(128) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name  VARCHAR(50)  NULL,
    avatar_path   VARCHAR(255) NULL,
    bio           VARCHAR(255) NULL,
    role          VARCHAR(16)  NOT NULL DEFAULT 'USER',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0=启用，1=禁用',
    created_at    DATETIME     NOT NULL,
    updated_at    DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_app_user_username (username),
    UNIQUE KEY uk_app_user_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE artist (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    bio         VARCHAR(1000) NULL,
    avatar_path VARCHAR(255) NULL,
    created_at  DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_artist_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE album (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    artist_id    BIGINT       NOT NULL,
    title        VARCHAR(200) NOT NULL,
    cover_path   VARCHAR(255) NULL,
    release_date DATE         NULL,
    description  VARCHAR(2000) NULL,
    created_at   DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_album_artist (artist_id),
    CONSTRAINT fk_album_artist FOREIGN KEY (artist_id) REFERENCES artist (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE track (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    album_id         BIGINT       NULL,
    artist_id        BIGINT       NOT NULL,
    title            VARCHAR(200) NOT NULL,
    genre            VARCHAR(50)  NULL,
    duration_seconds INT          NOT NULL,
    audio_path       VARCHAR(255) NOT NULL,
    cover_path       VARCHAR(255) NULL,
    play_count       BIGINT       NOT NULL DEFAULT 0,
    created_at       DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_track_artist (artist_id),
    KEY idx_track_album (album_id),
    KEY idx_track_genre (genre),
    KEY idx_track_play_count (play_count),
    KEY idx_track_title (title),
    CONSTRAINT fk_track_artist FOREIGN KEY (artist_id) REFERENCES artist (id) ON DELETE CASCADE,
    CONSTRAINT fk_track_album FOREIGN KEY (album_id) REFERENCES album (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE playlist (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    owner_id    BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500) NULL,
    cover_path  VARCHAR(255) NULL,
    visibility  VARCHAR(16)  NOT NULL DEFAULT 'PUBLIC' COMMENT 'PUBLIC / PRIVATE',
    created_at  DATETIME     NOT NULL,
    updated_at  DATETIME     NOT NULL,
    PRIMARY KEY (id),
    KEY idx_playlist_owner (owner_id),
    CONSTRAINT fk_playlist_owner FOREIGN KEY (owner_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE playlist_track (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    playlist_id BIGINT   NOT NULL,
    track_id    BIGINT   NOT NULL,
    position    INT      NOT NULL,
    added_at    DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_playlist_track (playlist_id, track_id),
    KEY idx_playlist_track_track (track_id),
    CONSTRAINT fk_pt_playlist FOREIGN KEY (playlist_id) REFERENCES playlist (id) ON DELETE CASCADE,
    CONSTRAINT fk_pt_track FOREIGN KEY (track_id) REFERENCES track (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE favorite (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    target_type VARCHAR(16) NOT NULL COMMENT 'TRACK / PLAYLIST',
    target_id   BIGINT      NOT NULL,
    created_at  DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_favorite_target (user_id, target_type, target_id),
    KEY idx_favorite_target (target_type, target_id),
    CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE play_history (
    id        BIGINT   NOT NULL AUTO_INCREMENT,
    user_id   BIGINT   NOT NULL,
    track_id  BIGINT   NOT NULL,
    played_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_history_user_time (user_id, played_at),
    KEY idx_history_track (track_id),
    CONSTRAINT fk_history_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
    CONSTRAINT fk_history_track FOREIGN KEY (track_id) REFERENCES track (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
