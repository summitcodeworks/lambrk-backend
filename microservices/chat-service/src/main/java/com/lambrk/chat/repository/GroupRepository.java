package com.lambrk.chat.repository;

import com.lambrk.chat.entity.Group;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends MongoRepository<Group, String> {
    
    @Query(value = "{ 'members.userId': ?0 }", sort = "{ lastMessageAt: -1 }")
    List<Group> findGroupsByUserId(Long userId);
}