package com.lambrk.chat.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.CreatedDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Document(collection = "conversations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    
    @Id
    private String id;
    
    private Long participant1Id;
    
    private Long participant2Id;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    private LocalDateTime lastMessageAt;
}