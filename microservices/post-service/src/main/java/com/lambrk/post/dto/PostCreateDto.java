package com.lambrk.post.dto;

import com.lambrk.post.entity.Post;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class PostCreateDto {
    
    @NotNull(message = "Post type is required")
    private Post.PostType type;
    
    @NotBlank(message = "Content is required")
    private String content;
    
    @Size(max = 10, message = "Maximum 10 photos allowed per post")
    private List<String> photoUrls;
}