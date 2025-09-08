package com.lambrk.chat.service;

import com.lambrk.chat.dto.ConversationDto;
import com.lambrk.chat.dto.MessageDto;
import com.lambrk.chat.entity.Conversation;
import com.lambrk.chat.entity.Message;
import com.lambrk.chat.repository.ConversationRepository;
import com.lambrk.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public ConversationDto createOrGetConversation(Long userId1, Long userId2) {
        if (userId1.equals(userId2)) {
            throw new RuntimeException("Cannot create conversation with yourself");
        }

        Optional<Conversation> existingConversation = 
            conversationRepository.findConversationBetweenUsers(userId1, userId2);

        if (existingConversation.isPresent()) {
            return mapToDto(existingConversation.get());
        }

        Conversation conversation = new Conversation();
        conversation.setParticipant1Id(Math.min(userId1, userId2));
        conversation.setParticipant2Id(Math.max(userId1, userId2));
        
        Conversation savedConversation = conversationRepository.save(conversation);
        log.info("New conversation created between users {} and {}", userId1, userId2);
        
        return mapToDto(savedConversation);
    }

    public List<ConversationDto> getUserConversations(Long userId) {
        List<Conversation> conversations = conversationRepository.findConversationsByUserId(userId);
        return conversations.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Transactional
    public void updateLastMessageTime(Long conversationId) {
        conversationRepository.findById(String.valueOf(conversationId)).ifPresent(conversation -> {
            conversation.setLastMessageAt(LocalDateTime.now());
            conversationRepository.save(conversation);
        });
    }

    private ConversationDto mapToDto(Conversation conversation) {
        Optional<Message> lastMessage = messageRepository.findLatestMessageByConversationId(conversation.getId());
        
        return ConversationDto.builder()
            .id(Long.valueOf(conversation.getId()))
            .participant1Id(conversation.getParticipant1Id())
            .participant2Id(conversation.getParticipant2Id())
            .createdAt(conversation.getCreatedAt())
            .lastMessageAt(conversation.getLastMessageAt())
            .lastMessage(lastMessage.map(this::mapMessageToDto).orElse(null))
            .build();
    }

    private MessageDto mapMessageToDto(Message message) {
        return MessageDto.builder()
            .id(Long.valueOf(message.getId()))
            .conversationId(Long.valueOf(message.getConversationId()))
            .groupId(Long.valueOf(message.getGroupId()))
            .senderId(message.getSenderId())
            .content(message.getContent())
            .type(message.getType())
            .timestamp(message.getTimestamp())
            .isRead(message.isRead())
            .build();
    }
}