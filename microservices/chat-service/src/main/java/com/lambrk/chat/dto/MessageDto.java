package com.lambrk.chat.dto;

import com.lambrk.chat.entity.Message;
import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@Builder
public class MessageDto {
    
    private Long id;
    private Long conversationId;
    private Long groupId;
    private Long senderId;
    private String content;
    private Message.MessageType type;
    private LocalDateTime timestamp;
    private boolean isRead;
}