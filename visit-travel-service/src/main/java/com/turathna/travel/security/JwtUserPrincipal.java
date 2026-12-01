package com.turathna.travel.security;

public record JwtUserPrincipal(Integer userId, String username, String role) {
}
