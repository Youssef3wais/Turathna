package com.turathna.authentication.dto;

import com.turathna.authentication.model.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    
    private Long userId;
    private String username;
    private String email;
    private UserRole role;
    private String token;
}