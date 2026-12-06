package com.musiconline.comment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.musiconline.catalog.mapper.TrackMapper;
import com.musiconline.comment.dto.CommentRequest;
import com.musiconline.comment.dto.CommentView;
import com.musiconline.comment.entity.TrackComment;
import com.musiconline.comment.mapper.TrackCommentMapper;
import com.musiconline.common.exception.BusinessException;
import com.musiconline.user.entity.AppUser;
import com.musiconline.user.mapper.AppUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private static final int MAX_COMMENTS = 100;

    private final TrackCommentMapper commentMapper;
    private final TrackMapper trackMapper;
    private final AppUserMapper userMapper;

    public List<CommentView> list(Long trackId, Long viewerId) {
        requireTrack(trackId);
        List<TrackComment> comments = commentMapper.selectList(
                new LambdaQueryWrapper<TrackComment>()
                        .eq(TrackComment::getTrackId, trackId)
                        .orderByDesc(TrackComment::getCreatedAt)
                        .last("LIMIT " + MAX_COMMENTS));
        if (comments.isEmpty()) {
            return List.of();
        }

        Map<Long, AppUser> users = userMapper.selectBatchIds(
                        comments.stream().map(TrackComment::getUserId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(AppUser::getId, Function.identity()));

        return comments.stream()
                .map(comment -> toView(comment, users.get(comment.getUserId()), viewerId))
                .toList();
    }

    @Transactional
    public CommentView create(Long trackId, Long userId, CommentRequest request) {
        requireTrack(trackId);
        LocalDateTime now = LocalDateTime.now();
        TrackComment comment = new TrackComment();
        comment.setTrackId(trackId);
        comment.setUserId(userId);
        comment.setContent(request.content().trim());
        comment.setCreatedAt(now);
        comment.setUpdatedAt(now);
        commentMapper.insert(comment);
        return toView(comment, userMapper.selectById(userId), userId);
    }

    @Transactional
    public void delete(Long commentId, Long userId, boolean admin) {
        TrackComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw BusinessException.notFound("评论不存在");
        }
        if (!admin && !comment.getUserId().equals(userId)) {
            throw BusinessException.forbidden("只能删除自己的评论");
        }
        commentMapper.deleteById(commentId);
    }

    private void requireTrack(Long trackId) {
        if (trackMapper.selectById(trackId) == null) {
            throw BusinessException.notFound("歌曲不存在");
        }
    }

    private CommentView toView(TrackComment comment, AppUser user, Long viewerId) {
        String userName = user == null
                ? "已注销用户"
                : StringUtils.hasText(user.getDisplayName())
                ? user.getDisplayName()
                : user.getUsername();
        return new CommentView(
                comment.getId(),
                comment.getTrackId(),
                comment.getUserId(),
                userName,
                user == null ? null : user.getAvatarPath(),
                comment.getContent(),
                comment.getCreatedAt(),
                viewerId != null && viewerId.equals(comment.getUserId()));
    }
}
