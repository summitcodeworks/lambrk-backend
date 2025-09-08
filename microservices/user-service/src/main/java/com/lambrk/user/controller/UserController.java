package com.lambrk.user.controller;

import com.lambrk.user.dto.*;
import com.lambrk.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<JwtAuthenticationResponse> registerUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
        try {
            JwtAuthenticationResponse response = userService.registerUser(registrationDto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> loginUser(@Valid @RequestBody UserLoginDto loginDto) {
        try {
            JwtAuthenticationResponse response = userService.loginUser(loginDto);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/google-login")
    public ResponseEntity<JwtAuthenticationResponse> loginWithGoogle(@RequestBody Map<String, String> googleData) {
        try {
            String googleId = googleData.get("googleId");
            String email = googleData.get("email");
            String name = googleData.get("name");
            
            JwtAuthenticationResponse response = userService.loginWithGoogle(googleId, email, name);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{userId}/profile")
    public ResponseEntity<UserProfileDto> getUserProfile(@PathVariable Long userId) {
        try {
            UserProfileDto profile = userService.getUserProfile(userId);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileDto> updateProfile(
            @RequestBody Map<String, String> profileData,
            Principal principal) {
        try {
            Long userId = Long.parseLong(principal.getName());
            String bio = profileData.get("bio");
            String avatarUrl = profileData.get("avatarUrl");
            
            UserProfileDto updatedProfile = userService.updateProfile(userId, bio, avatarUrl);
            return ResponseEntity.ok(updatedProfile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{userId}/follow")
    public ResponseEntity<Void> followUser(@PathVariable Long userId, Principal principal) {
        try {
            Long followerId = Long.parseLong(principal.getName());
            userService.followUser(followerId, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{userId}/unfollow")
    public ResponseEntity<Void> unfollowUser(@PathVariable Long userId, Principal principal) {
        try {
            Long followerId = Long.parseLong(principal.getName());
            userService.unfollowUser(followerId, userId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<Page<Long>> getFollowers(@PathVariable Long userId, Pageable pageable) {
        Page<Long> followers = userService.getFollowers(userId, pageable);
        return ResponseEntity.ok(followers);
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<Page<Long>> getFollowing(@PathVariable Long userId, Pageable pageable) {
        Page<Long> following = userService.getFollowing(userId, pageable);
        return ResponseEntity.ok(following);
    }
}