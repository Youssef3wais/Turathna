package com.turathna.publishing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PublishingModerationServiceApplicationTests {

    @LocalServerPort
    private int port;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Test
    void contextLoads() {
    }

    @Test
    void requiresAuthenticationAndRestrictsModerationToAdmins() throws Exception {
        assertEquals(401, get("/api/submissions/me", null).statusCode());
        assertEquals(401, get("/api/moderation/pending", null).statusCode());
        assertEquals(
                200, get("/api/submissions/me", token("PUBLISHER", 42)).statusCode());
        assertEquals(
                403,
                get("/api/moderation/pending", token("PUBLISHER", 42)).statusCode());
        assertEquals(
                403,
                delete("/api/moderation/published/posts/12", token("PUBLISHER", 42))
                        .statusCode());
        assertEquals(
                403,
                delete("/api/moderation/published/places/23", token("PUBLISHER", 42))
                        .statusCode());
        assertEquals(
                200, get("/api/moderation/pending", token("ADMIN", 7)).statusCode());
        assertEquals(
                401, delete("/api/moderation/published/posts/12", null).statusCode());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(
                request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> delete(String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .DELETE();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(
                request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String token(String role, int userId) {
        return Jwts.builder()
                .subject("user@example.test")
                .claim("userId", userId)
                .claim("role", role)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(
                        jwtSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
