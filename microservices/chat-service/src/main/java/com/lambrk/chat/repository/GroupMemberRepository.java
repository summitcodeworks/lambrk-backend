package com.lambrk.chat.repository;

import com.lambrk.chat.entity.GroupMember;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupMemberRepository extends MongoRepository<GroupMember, String> {
    
    List<GroupMember> findByGroupId(String groupId);
    
    List<GroupMember> findByUserId(Long userId);
    
    Optional<GroupMember> findByGroupIdAndUserId(String groupId, Long userId);
    
    void deleteByGroupIdAndUserId(String groupId, Long userId);
}