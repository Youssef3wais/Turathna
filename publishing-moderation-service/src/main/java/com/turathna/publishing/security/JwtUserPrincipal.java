package com.turathna.publishing.security;

public record JwtUserPrincipal(Integer userId, String username, String role) {
}
