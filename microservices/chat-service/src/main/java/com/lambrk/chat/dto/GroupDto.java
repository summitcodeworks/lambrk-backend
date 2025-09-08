package com.lambrk.chat.dto;

import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class GroupDto {
    
    private Long id;
    private String name;
    private Long creatorId;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private List<Long> memberIds;
    private MessageDto lastMessage;
}