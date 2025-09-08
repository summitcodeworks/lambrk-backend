package com.lambrk.user.repository;

import com.lambrk.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByGoogleId(String googleId);
    
    boolean existsByEmail(String email);
    
    boolean existsByUsername(String username);
    
    @Query("SELECT COUNT(f) FROM Follower f WHERE f.userId = :userId")
    Long countFollowers(Long userId);
    
    @Query("SELECT COUNT(f) FROM Follower f WHERE f.followerId = :userId")
    Long countFollowing(Long userId);
}