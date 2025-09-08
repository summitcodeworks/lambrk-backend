package com.lambrk.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "followers", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "follower_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Follower {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "follower_id", nullable = false)
    private Long followerId;
    
    @CreationTimestamp
    private LocalDateTime followedAt;
}