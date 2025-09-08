package com.lambrk.chat.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatMessageDto {
    
    private String conversationId;
    private String groupId;
    
    @NotBlank(message = "Message content is required")
    private String content;
}