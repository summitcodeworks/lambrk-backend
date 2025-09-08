package com.lambrk.post.dto;

import com.lambrk.post.entity.Post;
import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PostDto {
    
    private Long id;
    private Long userId;
    private Post.PostType type;
    private String content;
    private List<String> photoUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}