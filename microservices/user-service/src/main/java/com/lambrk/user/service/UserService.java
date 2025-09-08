package com.lambrk.user.service;

import com.lambrk.user.dto.*;
import com.lambrk.user.entity.Follower;
import com.lambrk.user.entity.User;
import com.lambrk.user.repository.FollowerRepository;
import com.lambrk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    @Transactional
    public JwtAuthenticationResponse registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setEmail(registrationDto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registrationDto.getPassword()));
        user.setUsername(registrationDto.getUsername());
        user.setFullName(registrationDto.getFullName());
        user.setAuthProvider(User.AuthProvider.LOCAL);

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getEmail());

        String token = jwtTokenService.generateToken(savedUser.getId());
        UserProfileDto userProfile = buildUserProfile(savedUser);

        return new JwtAuthenticationResponse(token, userProfile);
    }

    public JwtAuthenticationResponse loginUser(UserLoginDto loginDto) {
        User user = userRepository.findByEmail(loginDto.getEmail())
            .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(loginDto.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtTokenService.generateToken(user.getId());
        UserProfileDto userProfile = buildUserProfile(user);

        log.info("User logged in: {}", user.getEmail());
        return new JwtAuthenticationResponse(token, userProfile);
    }

    @Transactional
    public JwtAuthenticationResponse loginWithGoogle(String googleId, String email, String name) {
        User user = userRepository.findByGoogleId(googleId)
            .or(() -> userRepository.findByEmail(email))
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setFullName(name);
                newUser.setUsername(generateUsername(email));
                newUser.setGoogleId(googleId);
                newUser.setAuthProvider(User.AuthProvider.GOOGLE);
                return userRepository.save(newUser);
            });

        if (user.getGoogleId() == null) {
            user.setGoogleId(googleId);
            user = userRepository.save(user);
        }

        String token = jwtTokenService.generateToken(user.getId());
        UserProfileDto userProfile = buildUserProfile(user);

        log.info("User logged in with Google: {}", user.getEmail());
        return new JwtAuthenticationResponse(token, userProfile);
    }

    public UserProfileDto getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return buildUserProfile(user);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, String bio, String avatarUrl) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        if (bio != null) user.setBio(bio);
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);

        User updatedUser = userRepository.save(user);
        return buildUserProfile(updatedUser);
    }

    @Transactional
    public void followUser(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new RuntimeException("Cannot follow yourself");
        }

        if (followerRepository.existsByUserIdAndFollowerId(targetUserId, userId)) {
            throw new RuntimeException("Already following this user");
        }

        Follower follower = new Follower();
        follower.setUserId(targetUserId);
        follower.setFollowerId(userId);
        followerRepository.save(follower);

        log.info("User {} followed user {}", userId, targetUserId);
    }

    @Transactional
    public void unfollowUser(Long userId, Long targetUserId) {
        followerRepository.deleteByUserIdAndFollowerId(targetUserId, userId);
        log.info("User {} unfollowed user {}", userId, targetUserId);
    }

    public Page<Long> getFollowers(Long userId, Pageable pageable) {
        return followerRepository.findFollowerIdsByUserId(userId, pageable);
    }

    public Page<Long> getFollowing(Long userId, Pageable pageable) {
        return followerRepository.findFollowingIdsByFollowerId(userId, pageable);
    }

    private UserProfileDto buildUserProfile(User user) {
        Long followersCount = userRepository.countFollowers(user.getId());
        Long followingCount = userRepository.countFollowing(user.getId());
        
        return UserProfileDto.builder()
            .id(user.getId())
            .email(user.getEmail())
            .username(user.getUsername())
            .fullName(user.getFullName())
            .bio(user.getBio())
            .avatarUrl(user.getAvatarUrl())
            .followersCount(followersCount)
            .followingCount(followingCount)
            .postsCount(0L) // Will be populated by Post Service
            .build();
    }

    private String generateUsername(String email) {
        String baseUsername = email.substring(0, email.indexOf("@"));
        String username = baseUsername;
        int counter = 1;
        
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter++;
        }
        
        return username;
    }
}