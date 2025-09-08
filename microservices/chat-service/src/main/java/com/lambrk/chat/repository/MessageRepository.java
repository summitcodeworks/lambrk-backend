package com.lambrk.chat.repository;

import com.lambrk.chat.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {
    
    Page<Message> findByConversationIdOrderByTimestampDesc(String conversationId, Pageable pageable);
    
    Page<Message> findByGroupIdOrderByTimestampDesc(String groupId, Pageable pageable);
    
    @Query(value = "{ conversationId: ?0 }", sort = "{ timestamp: -1 }")
    Optional<Message> findLatestMessageByConversationId(String conversationId);
    
    @Query(value = "{ groupId: ?0 }", sort = "{ timestamp: -1 }")
    Optional<Message> findLatestMessageByGroupId(String groupId);
}