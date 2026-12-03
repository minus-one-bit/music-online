package com.musiconline.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.favorite.entity.Favorite;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.playlist.entity.Playlist;
import com.musiconline.playlist.entity.PlaylistTrack;
import com.musiconline.playlist.mapper.PlaylistMapper;
import com.musiconline.playlist.mapper.PlaylistTrackMapper;
import com.musiconline.user.Roles;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 开发/演示种子数据：创建演示账号、歌单与收藏。
 * 曲库本身由 Flyway V2 负责，这里只处理依赖用户 id 的数据。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements ApplicationRunner {

    private final AppUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final PlaylistMapper playlistMapper;
    private final PlaylistTrackMapper playlistTrackMapper;
    private final FavoriteMapper favoriteMapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppUser admin = ensureUser("admin", "admin@music.local", "Admin123!", "管理员", Roles.ADMIN);
        AppUser demo = ensureUser("demo", "demo@music.local", "Demo123!", "演示用户", Roles.USER);

        if (!hasPlaylists(demo.getId())) {
            seedPlaylists(demo.getId());
        }
        if (!hasFavorites(demo.getId())) {
            seedFavorites(demo.getId());
        }
        log.info("Demo accounts ready: admin={} / demo={}", admin.getEmail(), demo.getEmail());
    }

    private AppUser ensureUser(String username, String email, String rawPassword,
                               String displayName, String role) {
        AppUser existing = userMapper.selectOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getEmail, email));
        if (existing != null) {
            return existing;
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setStatus(0);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    private boolean hasPlaylists(Long ownerId) {
        Long count = playlistMapper.selectCount(new LambdaQueryWrapper<Playlist>()
                .eq(Playlist::getOwnerId, ownerId));
        return count != null && count > 0;
    }

    private boolean hasFavorites(Long userId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId));
        return count != null && count > 0;
    }

    private void seedPlaylists(Long ownerId) {
        Long first = createPlaylist(ownerId, "深夜循环", "适合夜里慢慢听的歌。", "/media/seed/covers/playlist-01.svg");
        Long second = createPlaylist(ownerId, "通勤歌单", "地铁和公交上的节奏。", "/media/seed/covers/playlist-02.svg");
        Long third = createPlaylist(ownerId, "周末放松", "把音量调低一点。", "/media/seed/covers/playlist-03.svg");

        addTracks(first, List.of(1L, 2L, 11L));
        addTracks(second, List.of(3L, 4L, 7L, 8L));
        addTracks(third, List.of(5L, 6L, 9L, 10L, 12L));
    }

    private Long createPlaylist(Long ownerId, String name, String description, String cover) {
        Playlist playlist = new Playlist();
        playlist.setOwnerId(ownerId);
        playlist.setName(name);
        playlist.setDescription(description);
        playlist.setCoverPath(cover);
        playlist.setVisibility("PUBLIC");
        playlist.setCreatedAt(LocalDateTime.now());
        playlist.setUpdatedAt(LocalDateTime.now());
        playlistMapper.insert(playlist);
        return playlist.getId();
    }

    private void addTracks(Long playlistId, List<Long> trackIds) {
        int position = 0;
        for (Long trackId : trackIds) {
            PlaylistTrack row = new PlaylistTrack();
            row.setPlaylistId(playlistId);
            row.setTrackId(trackId);
            row.setPosition(position++);
            row.setAddedAt(LocalDateTime.now());
            playlistTrackMapper.insert(row);
        }
    }

    private void seedFavorites(Long userId) {
        favorite(userId, "TRACK", 3L);
        favorite(userId, "TRACK", 5L);
        favorite(userId, "TRACK", 11L);
        favorite(userId, "PLAYLIST", 1L);
    }

    private void favorite(Long userId, String type, Long targetId) {
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setTargetType(type);
        favorite.setTargetId(targetId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);
    }
}
