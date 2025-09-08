package com.lambrk.post.service;

import com.lambrk.post.dto.CommentCreateDto;
import com.lambrk.post.dto.CommentDto;
import com.lambrk.post.entity.Comment;
import com.lambrk.post.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentService {

    private final CommentRepository commentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public CommentDto createComment(Long postId, Long userId, CommentCreateDto commentCreateDto) {
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(commentCreateDto.getContent());
        comment.setParentId(commentCreateDto.getParentId());

        Comment savedComment = commentRepository.save(comment);
        log.info("New comment created by user {} on post {}", userId, postId);

        CommentDto commentDto = mapToDto(savedComment);
        
        messagingTemplate.convertAndSend("/topic/posts/" + postId + "/comments", commentDto);
        
        return commentDto;
    }

    public Page<CommentDto> getPostComments(Long postId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByPostIdAndParentIdIsNullOrderByCreatedAtDesc(postId, pageable);
        return comments.map(this::mapToDto);
    }

    public Page<CommentDto> getCommentReplies(Long commentId, Pageable pageable) {
        Page<Comment> replies = commentRepository.findByParentIdOrderByCreatedAtAsc(commentId, pageable);
        return replies.map(this::mapToDto);
    }

    private CommentDto mapToDto(Comment comment) {
        return CommentDto.builder()
            .id(comment.getId())
            .postId(comment.getPostId())
            .userId(comment.getUserId())
            .content(comment.getContent())
            .parentId(comment.getParentId())
            .createdAt(comment.getCreatedAt())
            .build();
    }
}