package com.lambrk.chat.controller;

import com.lambrk.chat.dto.*;
import com.lambrk.chat.service.ConversationService;
import com.lambrk.chat.service.GroupService;
import com.lambrk.chat.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ConversationService conversationService;
    private final GroupService groupService;
    private final MessageService messageService;

    @PostMapping("/conversations")
    public ResponseEntity<ConversationDto> createConversation(@RequestBody Map<String, Long> request, Principal principal) {
        try {
            Long userId = Long.parseLong(principal.getName());
            Long targetUserId = request.get("targetUserId");
            
            ConversationDto conversation = conversationService.createOrGetConversation(userId, targetUserId);
            return ResponseEntity.ok(conversation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationDto>> getUserConversations(Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        List<ConversationDto> conversations = conversationService.getUserConversations(userId);
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public ResponseEntity<Page<MessageDto>> getConversationMessages(@PathVariable Long conversationId, Pageable pageable) {
        Page<MessageDto> messages = messageService.getConversationMessages(conversationId, pageable);
        return ResponseEntity.ok(messages);
    }

    @PostMapping("/groups")
    public ResponseEntity<GroupDto> createGroup(@Valid @RequestBody CreateGroupDto createGroupDto, Principal principal) {
        try {
            Long creatorId = Long.parseLong(principal.getName());
            GroupDto group = groupService.createGroup(creatorId, createGroupDto);
            return ResponseEntity.ok(group);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/groups")
    public ResponseEntity<List<GroupDto>> getUserGroups(Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        List<GroupDto> groups = groupService.getUserGroups(userId);
        return ResponseEntity.ok(groups);
    }

    @PutMapping("/groups/{groupId}/members")
    public ResponseEntity<Void> addMemberToGroup(@PathVariable Long groupId, @RequestBody Map<String, Long> request) {
        try {
            Long userId = request.get("userId");
            groupService.addMemberToGroup(groupId, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/groups/{groupId}/members/{userId}")
    public ResponseEntity<Void> removeMemberFromGroup(@PathVariable Long groupId, @PathVariable Long userId) {
        try {
            groupService.removeMemberFromGroup(groupId, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/groups/{groupId}/messages")
    public ResponseEntity<Page<MessageDto>> getGroupMessages(@PathVariable Long groupId, Pageable pageable) {
        Page<MessageDto> messages = messageService.getGroupMessages(groupId, pageable);
        return ResponseEntity.ok(messages);
    }
}