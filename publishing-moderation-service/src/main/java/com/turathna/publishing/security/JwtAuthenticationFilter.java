package com.turathna.publishing.security;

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
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            try {
                Claims claims = jwtTokenService.parseClaims(
                        authorization.substring(7).trim());
                Integer userId = readUserId(claims);
                String username = claims.getSubject();
                String role = claims.get("role", String.class);
                if (username == null || username.isBlank()
                        || role == null || role.isBlank()) {
                    throw new IllegalArgumentException(
                            "JWT is missing required identity claims");
                }

                JwtUserPrincipal principal =
                        new JwtUserPrincipal(userId, username, role);
                var authentication = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            } catch (JwtException | IllegalArgumentException ex) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private Integer readUserId(Claims claims) {
        Object value = claims.get("userId");
        if (!(value instanceof Number number)
                || number.longValue() < 1
                || number.longValue() > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "JWT is missing a supported userId claim");
        }
        return number.intValue();
    }
}
