package com.lambrk.post.controller;

import com.lambrk.post.dto.PostCreateDto;
import com.lambrk.post.dto.PostDto;
import com.lambrk.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Slf4j
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostDto> createPost(@Valid @RequestBody PostCreateDto postCreateDto, Principal principal) {
        try {
            Long userId = Long.parseLong(principal.getName());
            PostDto createdPost = postService.createPost(userId, postCreateDto);
            return ResponseEntity.ok(createdPost);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDto> getPost(@PathVariable Long postId) {
        try {
            PostDto post = postService.getPost(postId);
            return ResponseEntity.ok(post);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<PostDto>> getUserPosts(@PathVariable Long userId, Pageable pageable) {
        Page<PostDto> posts = postService.getUserPosts(userId, pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> getUserPostCount(@PathVariable Long userId) {
        Long count = postService.getUserPostCount(userId);
        return ResponseEntity.ok(count);
    }
}