package com.lambrk.feed.service;

import com.lambrk.feed.client.PostServiceClient;
import com.lambrk.feed.client.UserServiceClient;
import com.lambrk.feed.dto.PostDto;
import com.lambrk.feed.entity.UserInteraction;
import com.lambrk.feed.repository.UserInteractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeedService {

    private final UserServiceClient userServiceClient;
    private final PostServiceClient postServiceClient;
    private final UserInteractionRepository userInteractionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public Page<PostDto> getFollowingFeed(Long userId, Pageable pageable) {
        try {
            Page<Long> followingIds = userServiceClient.getFollowing(userId, PageRequest.of(0, 1000));
            
            if (followingIds.isEmpty()) {
                return Page.empty(pageable);
            }
            
            List<Long> userIds = followingIds.getContent();
            return postServiceClient.getPostsByUserIds(userIds, pageable);
            
        } catch (Exception e) {
            log.error("Error fetching following feed for user {}", userId, e);
            return Page.empty(pageable);
        }
    }

    public Page<PostDto> getForYouFeed(Long userId, Pageable pageable) {
        try {
            List<Long> recommendedUserIds = getRecommendedUsers(userId);
            
            if (recommendedUserIds.isEmpty()) {
                return getFollowingFeed(userId, pageable);
            }
            
            return postServiceClient.getPostsByUserIds(recommendedUserIds, pageable);
            
        } catch (Exception e) {
            log.error("Error fetching for you feed for user {}", userId, e);
            return getFollowingFeed(userId, pageable);
        }
    }

    @Transactional
    public void recordInteraction(Long userId, Long postId, Long authorId, UserInteraction.InteractionType type) {
        UserInteraction interaction = new UserInteraction();
        interaction.setUserId(userId);
        interaction.setPostId(postId);
        interaction.setAuthorId(authorId);
        interaction.setType(type);
        
        userInteractionRepository.save(interaction);
        log.debug("Recorded {} interaction for user {} on post {}", type, userId, postId);
    }

    @KafkaListener(topics = "post-events")
    public void handlePostEvent(Map<String, Object> event) {
        try {
            String eventType = (String) event.get("eventType");
            
            if ("POST_CREATED".equals(eventType)) {
                Long postId = ((Number) event.get("postId")).longValue();
                Long userId = ((Number) event.get("userId")).longValue();
                
                PostDto newPost = new PostDto();
                newPost.setId(postId);
                newPost.setUserId(userId);
                
                messagingTemplate.convertAndSend("/topic/feeds/" + userId, newPost);
                log.debug("Notified followers of new post {} from user {}", postId, userId);
            }
            
        } catch (Exception e) {
            log.error("Error handling post event", e);
        }
    }

    private List<Long> getRecommendedUsers(Long userId) {
        List<Long> followingIds = new ArrayList<>();
        List<Long> interactedAuthors = new ArrayList<>();
        
        try {
            Page<Long> following = userServiceClient.getFollowing(userId, PageRequest.of(0, 100));
            followingIds = following.getContent();
            
            interactedAuthors = userInteractionRepository.findFrequentlyInteractedAuthors(userId, 3);
            
        } catch (Exception e) {
            log.error("Error getting recommendations for user {}", userId, e);
        }
        
        List<Long> recommended = new ArrayList<>(followingIds);
        
        interactedAuthors.stream()
            .filter(authorId -> !recommended.contains(authorId))
            .limit(10)
            .forEach(recommended::add);
            
        return recommended;
    }
}