package com.lambrk.user.repository;

import com.lambrk.user.entity.Follower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FollowerRepository extends JpaRepository<Follower, Long> {
    
    Optional<Follower> findByUserIdAndFollowerId(Long userId, Long followerId);
    
    boolean existsByUserIdAndFollowerId(Long userId, Long followerId);
    
    @Query("SELECT f.followerId FROM Follower f WHERE f.userId = :userId")
    Page<Long> findFollowerIdsByUserId(Long userId, Pageable pageable);
    
    @Query("SELECT f.userId FROM Follower f WHERE f.followerId = :followerId")
    Page<Long> findFollowingIdsByFollowerId(Long followerId, Pageable pageable);
    
    void deleteByUserIdAndFollowerId(Long userId, Long followerId);
}