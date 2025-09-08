package com.lambrk.chat.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Document(collection = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    
    @Id
    private String id;
    
    private String conversationId;
    
    private String groupId;
    
    private Long senderId;
    
    private String content;
    
    private MessageType type = MessageType.TEXT;
    
    @CreatedDate
    private LocalDateTime timestamp;
    
    private boolean isRead = false;
    
    public enum MessageType {
        TEXT, IMAGE, FILE
    }
}