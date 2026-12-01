package com.turathna.travel.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtAuthenticationFilterTest {

    private static final String SECRET =
            "8f4c9e2b7a1d6f3c0e5b8a2d9f4c7e1b6a3d8f0c5e2b9a7d4f1c6e8b3a0d5f2c";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticatesUsingVerifiedJwtIdentity() throws Exception {
        JwtAuthenticationFilter filter =
                new JwtAuthenticationFilter(new JwtTokenService(SECRET));
        MockHttpServletRequest request = requestWithBearer(token(SECRET, 12L));

        filter.doFilter(
                request, new MockHttpServletResponse(), new MockFilterChain());

        JwtUserPrincipal principal = assertInstanceOf(
                JwtUserPrincipal.class,
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getPrincipal());
        assertEquals(12, principal.userId());
        assertEquals("USER", principal.role());
    }

    @Test
    void rejectsJwtWithInvalidSignature() throws Exception {
        JwtAuthenticationFilter filter =
                new JwtAuthenticationFilter(new JwtTokenService(SECRET));
        MockHttpServletRequest request = requestWithBearer(
                token("a-different-long-enough-secret-value-123456789012345678901234567890", 12L));

        filter.doFilter(
                request, new MockHttpServletResponse(), new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private MockHttpServletRequest requestWithBearer(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }

    private String token(String secret, long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject("user@example.com")
                .claim("userId", userId)
                .claim("role", "USER")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(
                        secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
