package com.lambrk.chat.dto;

import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@Builder
public class ConversationDto {
    
    private Long id;
    private Long participant1Id;
    private Long participant2Id;
    private LocalDateTime createdAt;
    private LocalDateTime lastMessageAt;
    private MessageDto lastMessage;
}