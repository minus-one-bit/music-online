package com.musiconline.comment.service;

import com.musiconline.catalog.entity.Track;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.comment.dto.CommentRequest;
import com.musiconline.comment.dto.CommentView;
import com.musiconline.comment.entity.TrackComment;
import com.musiconline.comment.mapper.TrackCommentMapper;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private TrackCommentMapper commentMapper;
    @Mock
    private TrackMapper trackMapper;
    @Mock
    private AppUserMapper userMapper;

    @InjectMocks
    private CommentService commentService;

    private TrackComment comment(Long userId) {
        TrackComment comment = new TrackComment();
        comment.setId(1L);
        comment.setTrackId(5L);
        comment.setUserId(userId);
        comment.setContent("适合夜晚");
        comment.setCreatedAt(LocalDateTime.now());
        return comment;
    }

    private AppUser user(Long id, String displayName) {
        AppUser user = new AppUser();
        user.setId(id);
        user.setUsername("demo");
        user.setDisplayName(displayName);
        user.setAvatarPath("/avatar.png");
        return user;
    }

    @Test
    @DisplayName("评论列表返回作者信息与 mine 标记")
    void listsCommentsWithAuthor() {
        when(trackMapper.selectById(5L)).thenReturn(new Track());
        when(commentMapper.selectList(any())).thenReturn(List.of(comment(2L)));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(user(2L, "演示用户")));

        List<CommentView> views = commentService.list(5L, 2L);

        assertThat(views).hasSize(1);
        assertThat(views.get(0).userName()).isEqualTo("演示用户");
        assertThat(views.get(0).avatarUrl()).isEqualTo("/avatar.png");
        assertThat(views.get(0).mine()).isTrue();
    }

    @Test
    @DisplayName("发布评论会 trim 内容并返回本人评论")
    void createsComment() {
        when(trackMapper.selectById(5L)).thenReturn(new Track());
        when(userMapper.selectById(2L)).thenReturn(user(2L, "演示用户"));
        doAnswer(invocation -> {
            TrackComment saved = invocation.getArgument(0);
            saved.setId(9L);
            return 1;
        }).when(commentMapper).insert(any(TrackComment.class));

        CommentView view = commentService.create(5L, 2L, new CommentRequest("  好听  "));

        assertThat(view.id()).isEqualTo(9L);
        assertThat(view.content()).isEqualTo("好听");
        assertThat(view.mine()).isTrue();
        verify(commentMapper).insert(any(TrackComment.class));
    }

    @Test
    @DisplayName("不能删除别人的评论")
    void rejectsDeletingOthersComment() {
        when(commentMapper.selectById(1L)).thenReturn(comment(2L));

        assertThatThrownBy(() -> commentService.delete(1L, 3L, false))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("自己的评论");
        verify(commentMapper, never()).deleteById(1L);
    }

    @Test
    @DisplayName("管理员可以删除任意评论")
    void adminCanDeleteAnyComment() {
        when(commentMapper.selectById(1L)).thenReturn(comment(2L));

        commentService.delete(1L, 3L, true);

        verify(commentMapper).deleteById(1L);
    }
}
