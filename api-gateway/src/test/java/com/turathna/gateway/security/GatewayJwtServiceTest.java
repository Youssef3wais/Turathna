package com.turathna.gateway.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.Test;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class GatewayJwtServiceTest {

    private static final String SECRET =
            "8f4c9e2b7a1d6f3c0e5b8a2d9f4c7e1b6a3d8f0c5e2b9a7d4f1c6e8b3a0d5f2c";

    private final GatewayJwtService jwtService = new GatewayJwtService(SECRET);

    @Test
    void parsesSignedUnexpiredTokenAndIdentityClaims() {
        String token = token(SECRET);

        var claims = jwtService.parseClaims(token);

        assertEquals("user@example.com", claims.getSubject());
        assertEquals(12, ((Number) claims.get("userId")).intValue());
        assertEquals("USER", claims.get("role"));
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        String token = token("a-different-long-enough-secret-value-123456789012345678901234567890");

        assertThrows(JwtException.class, () -> jwtService.parseClaims(token));
    }

    private String token(String secret) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject("user@example.com")
                .claim("userId", 12L)
                .claim("role", "USER")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(
                        secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
