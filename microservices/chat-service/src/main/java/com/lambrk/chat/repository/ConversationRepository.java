package com.lambrk.chat.repository;

import com.lambrk.chat.entity.Conversation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends MongoRepository<Conversation, String> {
    
    @Query("{ $or: [ { $and: [ { participant1Id: ?0 }, { participant2Id: ?1 } ] }, { $and: [ { participant1Id: ?1 }, { participant2Id: ?0 } ] } ] }")
    Optional<Conversation> findConversationBetweenUsers(Long userId1, Long userId2);
    
    @Query(value = "{ $or: [ { participant1Id: ?0 }, { participant2Id: ?0 } ] }", sort = "{ lastMessageAt: -1 }")
    List<Conversation> findConversationsByUserId(Long userId);
}