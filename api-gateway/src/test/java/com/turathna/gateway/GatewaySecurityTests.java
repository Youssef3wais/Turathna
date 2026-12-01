package com.turathna.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sun.net.httpserver.HttpServer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewaySecurityTests {

    private static final String SECRET =
            "test-secret-test-secret-test-secret-test-secret-test-secret-1234";

    /** Echoes what the Gateway forwarded: query, X-User-Id and Authorization. */
    private static final HttpServer BACKEND = startBackend();

    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        String url = "http://localhost:" + BACKEND.getAddress().getPort();
        registry.add("jwt.secret", () -> SECRET);
        registry.add("turathna.services.authentication", () -> url);
        registry.add("turathna.services.content-discovery", () -> url);
        registry.add("turathna.services.visit-travel", () -> url);
        registry.add("turathna.services.publishing-moderation", () -> url);
    }

    @AfterAll
    static void stopBackend() {
        BACKEND.stop(0);
    }

    @Test
    void anonymousVisitorCanBrowseAndSearchPlaces() throws Exception {
        assertEquals(200, get("/api/places?page=0&size=9", null).statusCode());
        assertEquals(200, get("/api/places/search?query=luxor", null).statusCode());
    }

    @Test
    void badTokensDoNotBlockPublicReads() throws Exception {
        assertEquals(200, get("/api/places", token("USER", -60_000)).statusCode());
        assertEquals(200, get("/api/places", "not-a-jwt").statusCode());
    }

    @Test
    void protectedRoutesRequireAValidToken() throws Exception {
        assertEquals(401, get("/api/visits/history", null).statusCode());
        assertEquals(401, get("/api/visits/history", token("USER", -60_000)).statusCode());
        assertEquals(401, get("/api/submissions/me", "not-a-jwt").statusCode());
    }

    @Test
    void moderationAndContentWritesRequireAdmin() throws Exception {
        assertEquals(403, get("/api/moderation/pending", token("USER", 60_000)).statusCode());
        assertEquals(200, get("/api/moderation/pending", token("ADMIN", 60_000)).statusCode());

        HttpRequest anonymousWrite = request("/api/places/create", null)
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        assertEquals(401, send(anonymousWrite).statusCode());
    }

    @Test
    void identityComesFromTheTokenAndNotFromTheClient() throws Exception {
        String token = token("USER", 60_000);
        HttpRequest spoofed = request("/api/visits/history?userId=999", token)
                .header("X-User-Id", "999")
                .build();
        assertEquals("userId=42|42|Bearer " + token, send(spoofed).body());

        HttpRequest anonymous = request("/api/places", "not-a-jwt")
                .header("X-User-Id", "999")
                .build();
        assertEquals("null|null|null", send(anonymous).body());
    }

    @Test
    void preflightFromTheFrontendIsAllowed() throws Exception {
        HttpRequest preflight = request("/api/visits/history", null)
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization")
                .build();
        HttpResponse<String> response = send(preflight);

        assertEquals(200, response.statusCode());
        assertEquals("http://localhost:5173",
                response.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return send(request(path, token).build());
    }

    private HttpRequest.Builder request(String path, String token) {
        HttpRequest.Builder builder =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static String token(String role, long lifetimeMs) {
        return Jwts.builder()
                .subject("visitor@example.org")
                .claim("userId", 42)
                .claim("role", role)
                .expiration(new Date(System.currentTimeMillis() + lifetimeMs))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private static HttpServer startBackend() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                byte[] body = "%s|%s|%s".formatted(
                        exchange.getRequestURI().getRawQuery(),
                        exchange.getRequestHeaders().getFirst("X-User-Id"),
                        exchange.getRequestHeaders().getFirst("Authorization"))
                        .getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
