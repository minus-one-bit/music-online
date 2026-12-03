package com.musiconline.playlist.service;

import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.favorite.mapper.FavoriteMapper;
import com.musiconline.playlist.dto.AddTrackRequest;
import com.musiconline.playlist.dto.PlaylistView;
import com.musiconline.playlist.entity.Playlist;
import com.musiconline.playlist.entity.PlaylistTrack;
import com.musiconline.playlist.mapper.PlaylistMapper;
import com.musiconline.playlist.mapper.PlaylistTrackMapper;
import com.musiconline.security.AuthUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceTest {

    @Mock
    private PlaylistMapper playlistMapper;
    @Mock
    private PlaylistTrackMapper playlistTrackMapper;
    @Mock
    private TrackMapper trackMapper;
    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private PlaylistService playlistService;

    private AuthUser user(long id) {
        return new AuthUser(id, "u" + id + "@music.local", "u" + id, null, "USER", true);
    }

    private Playlist playlist(long id, long ownerId, String visibility) {
        Playlist playlist = new Playlist();
        playlist.setId(id);
        playlist.setOwnerId(ownerId);
        playlist.setName("test");
        playlist.setVisibility(visibility);
        return playlist;
    }

    @Test
    @DisplayName("匿名用户看不到私密歌单")
    void privatePlaylistIsHiddenFromAnonymous() {
        PlaylistView view = new PlaylistView();
        view.setId(1L);
        view.setOwnerId(2L);
        view.setVisibility("PRIVATE");
        when(playlistMapper.selectPlaylistViewById(1L)).thenReturn(view);

        assertThatThrownBy(() -> playlistService.get(1L, null))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("非所有者不能往歌单加歌")
    void nonOwnerCannotAddTrack() {
        when(playlistMapper.selectById(1L)).thenReturn(playlist(1L, 2L, "PUBLIC"));

        assertThatThrownBy(() -> playlistService.addTrack(1L, user(3L), new AddTrackRequest(5L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("自己的歌单");
    }

    @Test
    @DisplayName("重复加歌返回冲突")
    void duplicateTrackIsRejected() {
        when(playlistMapper.selectById(1L)).thenReturn(playlist(1L, 2L, "PUBLIC"));
        when(trackMapper.selectById(5L)).thenReturn(new Track());
        when(playlistTrackMapper.selectCount(any())).thenReturn(1L);

        assertThatThrownBy(() -> playlistService.addTrack(1L, user(2L), new AddTrackRequest(5L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已在歌单");
    }

    @Test
    @DisplayName("移出不在歌单中的歌曲返回未找到")
    void removeMissingTrackIsRejected() {
        when(playlistMapper.selectById(1L)).thenReturn(playlist(1L, 2L, "PUBLIC"));
        when(playlistTrackMapper.delete(any())).thenReturn(0);

        assertThatThrownBy(() -> playlistService.removeTrack(1L, user(2L), 9L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("所有者可以正常加歌")
    void ownerCanAddTrack() {
        when(playlistMapper.selectById(1L)).thenReturn(playlist(1L, 2L, "PUBLIC"));
        when(trackMapper.selectById(5L)).thenReturn(new Track());
        when(playlistTrackMapper.selectCount(any())).thenReturn(0L);
        when(playlistTrackMapper.selectOne(any())).thenReturn(null);
        when(playlistTrackMapper.insert(any(PlaylistTrack.class))).thenReturn(1);

        playlistService.addTrack(1L, user(2L), new AddTrackRequest(5L));

        org.mockito.Mockito.verify(playlistTrackMapper).insert(any(PlaylistTrack.class));
    }
}
