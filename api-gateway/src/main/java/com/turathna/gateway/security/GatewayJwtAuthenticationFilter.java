package com.turathna.gateway.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GatewayJwtAuthenticationFilter extends OncePerRequestFilter {

    private final GatewayJwtService jwtService;

    public GatewayJwtAuthenticationFilter(GatewayJwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        HttpServletRequest downstreamRequest = request;
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                String token = authorization.substring(7).trim();
                Claims claims = jwtService.parseClaims(token);
                Long userId = readUserId(claims);
                String username = claims.getSubject();
                String role = claims.get("role", String.class);
                if (username == null || username.isBlank()
                        || role == null || role.isBlank()) {
                    throw new IllegalArgumentException(
                            "JWT is missing required identity claims");
                }

                var authentication = new UsernamePasswordAuthenticationToken(
                        userId,
                        token,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
                if (isPublishingRequest(request.getRequestURI())) {
                    downstreamRequest =
                            new GatewayIdentityRequestWrapper(request, userId);
                }
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(downstreamRequest, response);
    }

    private boolean isPublishingRequest(String path) {
        return path.equals("/api/submissions")
                || path.startsWith("/api/submissions/")
                || path.equals("/api/moderation")
                || path.startsWith("/api/moderation/");
    }

    private Long readUserId(Claims claims) {
        Object value = claims.get("userId");
        if (!(value instanceof Number number) || number.longValue() < 1) {
            throw new IllegalArgumentException(
                    "JWT is missing a valid userId claim");
        }
        return number.longValue();
    }
}
