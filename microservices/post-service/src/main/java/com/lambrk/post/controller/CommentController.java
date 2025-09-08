package com.lambrk.post.controller;

import com.lambrk.post.dto.CommentCreateDto;
import com.lambrk.post.dto.CommentDto;
import com.lambrk.post.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDto> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateDto commentCreateDto,
            Principal principal) {
        try {
            Long userId = Long.parseLong(principal.getName());
            CommentDto createdComment = commentService.createComment(postId, userId, commentCreateDto);
            return ResponseEntity.ok(createdComment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<Page<CommentDto>> getPostComments(@PathVariable Long postId, Pageable pageable) {
        Page<CommentDto> comments = commentService.getPostComments(postId, pageable);
        return ResponseEntity.ok(comments);
    }

    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<Page<CommentDto>> getCommentReplies(@PathVariable Long commentId, Pageable pageable) {
        Page<CommentDto> replies = commentService.getCommentReplies(commentId, pageable);
        return ResponseEntity.ok(replies);
    }
}