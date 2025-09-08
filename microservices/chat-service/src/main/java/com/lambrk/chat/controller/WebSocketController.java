package com.lambrk.chat.controller;

import com.lambrk.chat.dto.ChatMessageDto;
import com.lambrk.chat.dto.MessageDto;
import com.lambrk.chat.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {

    private final MessageService messageService;

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessageDto chatMessage, Principal principal) {
        try {
            Long senderId = Long.parseLong(principal.getName());
            Long conversationId = chatMessage.getConversationId() != null ? 
                Long.parseLong(chatMessage.getConversationId()) : null;
            Long groupId = chatMessage.getGroupId() != null ? 
                Long.parseLong(chatMessage.getGroupId()) : null;
            
            MessageDto message = messageService.sendMessage(senderId, chatMessage.getContent(), conversationId, groupId);
            log.debug("WebSocket message sent: {}", message.getId());
            
        } catch (Exception e) {
            log.error("Error sending WebSocket message", e);
        }
    }

    @MessageMapping("/chat.groupMessage")
    public void sendGroupMessage(@Payload ChatMessageDto chatMessage, Principal principal) {
        try {
            Long senderId = Long.parseLong(principal.getName());
            Long groupId = Long.parseLong(chatMessage.getGroupId());
            
            MessageDto message = messageService.sendMessage(senderId, chatMessage.getContent(), null, groupId);
            log.debug("WebSocket group message sent: {}", message.getId());
            
        } catch (Exception e) {
            log.error("Error sending WebSocket group message", e);
        }
    }
}