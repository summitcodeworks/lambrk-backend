package com.lambrk.feed.controller;

import com.lambrk.feed.dto.PostDto;
import com.lambrk.feed.entity.UserInteraction;
import com.lambrk.feed.service.FeedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/feeds")
@RequiredArgsConstructor
@Slf4j
public class FeedController {

    private final FeedService feedService;

    @GetMapping("/following")
    public ResponseEntity<Page<PostDto>> getFollowingFeed(Principal principal, Pageable pageable) {
        try {
            Long userId = Long.parseLong(principal.getName());
            Page<PostDto> feed = feedService.getFollowingFeed(userId, pageable);
            return ResponseEntity.ok(feed);
        } catch (Exception e) {
            log.error("Error getting following feed", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/for-you")
    public ResponseEntity<Page<PostDto>> getForYouFeed(Principal principal, Pageable pageable) {
        try {
            Long userId = Long.parseLong(principal.getName());
            Page<PostDto> feed = feedService.getForYouFeed(userId, pageable);
            return ResponseEntity.ok(feed);
        } catch (Exception e) {
            log.error("Error getting for you feed", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/interactions")
    public ResponseEntity<Void> recordInteraction(@RequestBody Map<String, Object> interactionData, Principal principal) {
        try {
            Long userId = Long.parseLong(principal.getName());
            Long postId = ((Number) interactionData.get("postId")).longValue();
            Long authorId = ((Number) interactionData.get("authorId")).longValue();
            String typeStr = (String) interactionData.get("type");
            
            UserInteraction.InteractionType type = UserInteraction.InteractionType.valueOf(typeStr.toUpperCase());
            
            feedService.recordInteraction(userId, postId, authorId, type);
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("Error recording interaction", e);
            return ResponseEntity.badRequest().build();
        }
    }
}