package com.lambrk.post.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentCreateDto {
    
    @NotBlank(message = "Comment content is required")
    private String content;
    
    private Long parentId;
}