package com.lambrk.post.service;

import com.lambrk.post.dto.PostCreateDto;
import com.lambrk.post.dto.PostDto;
import com.lambrk.post.entity.Post;
import com.lambrk.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final PostRepository postRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public PostDto createPost(Long userId, PostCreateDto postCreateDto) {
        Post post = new Post();
        post.setUserId(userId);
        post.setType(postCreateDto.getType());
        post.setContent(postCreateDto.getContent());
        post.setPhotoUrls(postCreateDto.getPhotoUrls());

        Post savedPost = postRepository.save(post);
        log.info("New post created by user {} with id {}", userId, savedPost.getId());

        publishPostCreatedEvent(savedPost);

        return mapToDto(savedPost);
    }

    public PostDto getPost(Long postId) {
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        return mapToDto(post);
    }

    public Page<PostDto> getUserPosts(Long userId, Pageable pageable) {
        Page<Post> posts = postRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return posts.map(this::mapToDto);
    }

    public Long getUserPostCount(Long userId) {
        return postRepository.countByUserId(userId);
    }

    public Page<PostDto> getPostsByUserIds(List<Long> userIds, Pageable pageable) {
        Page<Post> posts = postRepository.findByUserIdInOrderByCreatedAtDesc(userIds, pageable);
        return posts.map(this::mapToDto);
    }

    private void publishPostCreatedEvent(Post post) {
        Map<String, Object> event = Map.of(
            "eventType", "POST_CREATED",
            "postId", post.getId(),
            "userId", post.getUserId(),
            "timestamp", post.getCreatedAt()
        );
        
        kafkaTemplate.send("post-events", event);
        log.debug("Published post created event for post {}", post.getId());
    }

    private PostDto mapToDto(Post post) {
        return PostDto.builder()
            .id(post.getId())
            .userId(post.getUserId())
            .type(post.getType())
            .content(post.getContent())
            .photoUrls(post.getPhotoUrls())
            .createdAt(post.getCreatedAt())
            .updatedAt(post.getUpdatedAt())
            .build();
    }
}