package com.lambrk.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JwtAuthenticationResponse {
    
    private String token;
    private String tokenType = "Bearer";
    private UserProfileDto user;
    
    public JwtAuthenticationResponse(String token, UserProfileDto user) {
        this.token = token;
        this.user = user;
    }
}