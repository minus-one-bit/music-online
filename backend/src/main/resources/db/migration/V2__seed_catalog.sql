-- 曲库种子数据。用户名下的歌单/收藏由 DataInitializer 在应用启动时创建。

INSERT INTO artist (id, name, bio, avatar_path, created_at) VALUES
(1, '林间电台', '把风声、吉他和城市边缘的故事录成歌。', '/media/seed/covers/artist-01.svg', NOW()),
(2, 'Neon Harbor', '合成器与低频构成的夜间港口。', '/media/seed/covers/artist-02.svg', NOW()),
(3, '北纬三十度', '流行旋律里记录四季与日常。', '/media/seed/covers/artist-03.svg', NOW()),
(4, 'Blue Lantern Trio', '一支偏爱深夜的爵士三重奏。', '/media/seed/covers/artist-04.svg', NOW()),
(5, '纸飞机乐队', '在失真吉他和鼓点里逆风起飞。', '/media/seed/covers/artist-05.svg', NOW()),
(6, '晨雾钢琴', '钢琴独奏与清晨的留白。', '/media/seed/covers/artist-06.svg', NOW());

INSERT INTO album (id, artist_id, title, cover_path, release_date, description, created_at) VALUES
(1, 1, '松针与晚风', '/media/seed/covers/album-01.svg', '2024-05-12', '一张关于森林、旧路和傍晚的民谣专辑。', NOW()),
(2, 2, 'Night Signal', '/media/seed/covers/album-02.svg', '2023-11-03', '为夜行的人准备的电子信号。', NOW()),
(3, 3, '城市温度', '/media/seed/covers/album-03.svg', '2025-03-18', '六首歌，六个普通人的城市片段。', NOW()),
(4, 4, 'Small Hours', '/media/seed/covers/album-04.svg', '2022-09-09', '凌晨两点之后才适合听的爵士。', NOW()),
(5, 5, '逆风起飞', '/media/seed/covers/album-05.svg', '2024-08-24', '把没说完的话写进副歌。', NOW()),
(6, 6, '清晨练习曲', '/media/seed/covers/album-06.svg', '2021-01-15', '钢琴与晨雾，适合慢慢醒来。', NOW());

INSERT INTO track (id, album_id, artist_id, title, genre, duration_seconds, audio_path, cover_path, play_count, created_at) VALUES
(1, 1, 1, '松针落下之前', 'Folk', 12, '/media/seed/audio/track-01.wav', '/media/seed/covers/album-01.svg', 1280, NOW()),
(2, 1, 1, '旧公路', 'Folk', 10, '/media/seed/audio/track-02.wav', '/media/seed/covers/album-01.svg', 960, NOW()),
(3, 2, 2, 'Harbor Lights', 'Electronic', 14, '/media/seed/audio/track-03.wav', '/media/seed/covers/album-02.svg', 2100, NOW()),
(4, 2, 2, 'Afterglow', 'Electronic', 11, '/media/seed/audio/track-04.wav', '/media/seed/covers/album-02.svg', 1750, NOW()),
(5, 3, 3, '城市温度', 'Pop', 13, '/media/seed/audio/track-05.wav', '/media/seed/covers/album-03.svg', 3200, NOW()),
(6, 3, 3, '傍晚六点', 'Pop', 9, '/media/seed/audio/track-06.wav', '/media/seed/covers/album-03.svg', 2400, NOW()),
(7, 4, 4, 'Blue Lantern', 'Jazz', 15, '/media/seed/audio/track-07.wav', '/media/seed/covers/album-04.svg', 880, NOW()),
(8, 4, 4, 'Small Hours', 'Jazz', 12, '/media/seed/audio/track-08.wav', '/media/seed/covers/album-04.svg', 760, NOW()),
(9, 5, 5, '逆风起飞', 'Rock', 14, '/media/seed/audio/track-09.wav', '/media/seed/covers/album-05.svg', 1900, NOW()),
(10, 5, 5, '纸飞机', 'Rock', 10, '/media/seed/audio/track-10.wav', '/media/seed/covers/album-05.svg', 1450, NOW()),
(11, 6, 6, '清晨练习曲', 'Classical', 16, '/media/seed/audio/track-11.wav', '/media/seed/covers/album-06.svg', 620, NOW()),
(12, 6, 6, '雾散之后', 'Ambient', 13, '/media/seed/audio/track-12.wav', '/media/seed/covers/album-06.svg', 540, NOW());
