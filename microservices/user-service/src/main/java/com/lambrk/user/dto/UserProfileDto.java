package com.lambrk.user.dto;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class UserProfileDto {
    
    private Long id;
    private String email;
    private String username;
    private String fullName;
    private String bio;
    private String avatarUrl;
    private Long followersCount;
    private Long followingCount;
    private Long postsCount;
}