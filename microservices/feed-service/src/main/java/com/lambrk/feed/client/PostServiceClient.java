package com.lambrk.feed.client;

import com.lambrk.feed.dto.PostDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "post-service")
public interface PostServiceClient {
    
    @GetMapping("/api/posts/users")
    Page<PostDto> getPostsByUserIds(@RequestParam List<Long> userIds, Pageable pageable);
}