package com.musiconline.comment.controller;

import com.musiconline.comment.dto.CommentRequest;
import com.musiconline.comment.dto.CommentView;
import com.musiconline.comment.service.CommentService;
import com.musiconline.common.api.ApiResponse;
import com.musiconline.security.AuthUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/api/tracks/{trackId}/comments")
    public ApiResponse<List<CommentView>> list(@PathVariable Long trackId,
                                               @AuthenticationPrincipal AuthUser principal) {
        Long viewerId = principal == null ? null : principal.getId();
        return ApiResponse.ok(commentService.list(trackId, viewerId));
    }

    @PostMapping("/api/tracks/{trackId}/comments")
    public ApiResponse<CommentView> create(@PathVariable Long trackId,
                                           @AuthenticationPrincipal AuthUser principal,
                                           @Valid @RequestBody CommentRequest request) {
        return ApiResponse.ok("评论已发布",
                commentService.create(trackId, principal.getId(), request));
    }

    @DeleteMapping("/api/comments/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    @AuthenticationPrincipal AuthUser principal) {
        commentService.delete(id, principal.getId(), "ADMIN".equals(principal.getRole()));
        return ApiResponse.ok("评论已删除", null);
    }
}
