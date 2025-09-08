package com.lambrk.chat.service;

import com.lambrk.chat.dto.MessageDto;
import com.lambrk.chat.entity.Message;
import com.lambrk.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageService {

    private final MessageRepository messageRepository;
    private final ConversationService conversationService;
    private final GroupService groupService;
    private final SimpMessagingTemplate messagingTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public MessageDto sendMessage(Long senderId, String content, Long conversationId, Long groupId) {
        Message message = new Message();
        message.setSenderId(senderId);
        message.setContent(content);
        message.setConversationId(String.valueOf(conversationId));
        message.setGroupId(String.valueOf(groupId));
        
        Message savedMessage = messageRepository.save(message);
        
        if (conversationId != null) {
            conversationService.updateLastMessageTime(conversationId);
            messagingTemplate.convertAndSend("/topic/conversations/" + conversationId, mapToDto(savedMessage));
            log.info("Message sent in conversation {} by user {}", conversationId, senderId);
        } else if (groupId != null) {
            groupService.updateLastMessageTime(groupId);
            messagingTemplate.convertAndSend("/topic/groups/" + groupId, mapToDto(savedMessage));
            log.info("Message sent in group {} by user {}", groupId, senderId);
        }
        
        publishMessageEvent(savedMessage);
        
        return mapToDto(savedMessage);
    }

    public Page<MessageDto> getConversationMessages(Long conversationId, Pageable pageable) {
        Page<Message> messages = messageRepository.findByConversationIdOrderByTimestampDesc(String.valueOf(conversationId), pageable);
        return messages.map(this::mapToDto);
    }

    public Page<MessageDto> getGroupMessages(Long groupId, Pageable pageable) {
        Page<Message> messages = messageRepository.findByGroupIdOrderByTimestampDesc(String.valueOf(groupId), pageable);
        return messages.map(this::mapToDto);
    }

    private void publishMessageEvent(Message message) {
        Map<String, Object> event = Map.of(
            "eventType", "MESSAGE_SENT",
            "messageId", message.getId(),
            "senderId", message.getSenderId(),
            "conversationId", message.getConversationId() != null ? message.getConversationId() : 0,
            "groupId", message.getGroupId() != null ? message.getGroupId() : 0,
            "timestamp", message.getTimestamp()
        );
        
        kafkaTemplate.send("message-events", event);
        log.debug("Published message event for message {}", message.getId());
    }

    private MessageDto mapToDto(Message message) {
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