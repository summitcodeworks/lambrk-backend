package com.lambrk.chat.service;

import com.lambrk.chat.dto.CreateGroupDto;
import com.lambrk.chat.dto.GroupDto;
import com.lambrk.chat.dto.MessageDto;
import com.lambrk.chat.entity.Group;
import com.lambrk.chat.entity.GroupMember;
import com.lambrk.chat.entity.Message;
import com.lambrk.chat.repository.GroupMemberRepository;
import com.lambrk.chat.repository.GroupRepository;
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
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final MessageRepository messageRepository;

    @Transactional
    public GroupDto createGroup(Long creatorId, CreateGroupDto createGroupDto) {
        Group group = new Group();
        group.setName(createGroupDto.getName());
        group.setCreatorId(creatorId);
        
        Group savedGroup = groupRepository.save(group);
        
        GroupMember creatorMember = new GroupMember();
        creatorMember.setGroupId(savedGroup.getId());
        creatorMember.setUserId(creatorId);
        groupMemberRepository.save(creatorMember);
        
        for (Long memberId : createGroupDto.getMembers()) {
            if (!memberId.equals(creatorId)) {
                GroupMember member = new GroupMember();
                member.setGroupId(savedGroup.getId());
                member.setUserId(memberId);
                groupMemberRepository.save(member);
            }
        }
        
        log.info("New group '{}' created by user {} with {} members", 
                savedGroup.getName(), creatorId, createGroupDto.getMembers().size());
        
        return mapToDto(savedGroup);
    }

    public List<GroupDto> getUserGroups(Long userId) {
        List<Group> groups = groupRepository.findGroupsByUserId(userId);
        return groups.stream()
            .map(this::mapToDto)
            .collect(Collectors.toList());
    }

    @Transactional
    public void addMemberToGroup(Long groupId, Long userId) {
        if (groupMemberRepository.findByGroupIdAndUserId(String.valueOf(groupId), userId).isPresent()) {
            throw new RuntimeException("User is already a member of this group");
        }
        
        GroupMember member = new GroupMember();
        member.setGroupId(String.valueOf(groupId));
        member.setUserId(userId);
        groupMemberRepository.save(member);
        
        log.info("User {} added to group {}", userId, groupId);
    }

    @Transactional
    public void removeMemberFromGroup(Long groupId, Long userId) {
        groupMemberRepository.deleteByGroupIdAndUserId(String.valueOf(groupId), userId);
        log.info("User {} removed from group {}", userId, groupId);
    }

    @Transactional
    public void updateLastMessageTime(Long groupId) {
        groupRepository.findById(String.valueOf(groupId)).ifPresent(group -> {
            group.setLastMessageAt(LocalDateTime.now());
            groupRepository.save(group);
        });
    }

    private GroupDto mapToDto(Group group) {
        List<Long> memberIds = groupMemberRepository.findByGroupId(group.getId())
            .stream()
            .map(GroupMember::getUserId)
            .collect(Collectors.toList());
            
        Optional<Message> lastMessage = messageRepository.findLatestMessageByGroupId(group.getId());
        
        return GroupDto.builder()
            .id(Long.valueOf(group.getId()))
            .name(group.getName())
            .creatorId(group.getCreatorId())
            .createdAt(group.getCreatedAt())
            .lastMessageAt(group.getLastMessageAt())
            .memberIds(memberIds)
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