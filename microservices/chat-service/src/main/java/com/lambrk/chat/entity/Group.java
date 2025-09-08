package com.lambrk.chat.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.annotation.CreatedDate;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "chat_groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Group {
    
    @Id
    private String id;
    
    private String name;
    
    private Long creatorId;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    private LocalDateTime lastMessageAt;
    
    private List<GroupMember> members;
}