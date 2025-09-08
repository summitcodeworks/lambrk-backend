package com.lambrk.feed.repository;

import com.lambrk.feed.entity.UserInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserInteractionRepository extends JpaRepository<UserInteraction, Long> {
    
    @Query("SELECT ui.authorId, COUNT(ui) as score FROM UserInteraction ui " +
           "WHERE ui.userId = :userId " +
           "GROUP BY ui.authorId " +
           "ORDER BY score DESC")
    List<Object[]> findUserInteractionScores(Long userId);
    
    @Query("SELECT ui.authorId FROM UserInteraction ui " +
           "WHERE ui.userId = :userId " +
           "GROUP BY ui.authorId " +
           "HAVING COUNT(ui) >= :minInteractions")
    List<Long> findFrequentlyInteractedAuthors(Long userId, int minInteractions);
}