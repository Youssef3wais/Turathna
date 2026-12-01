package com.turathna.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutingIntegrationTests {

    private static final AtomicReference<String> publishingUserId =
            new AtomicReference<>();
    private static final AtomicReference<String> publishingAuthorization =
            new AtomicReference<>();
    private static final AtomicReference<String> visitAuthorization =
            new AtomicReference<>();
    private static HttpServer authenticationBackend;
    private static HttpServer discoveryBackend;
    private static HttpServer visitTravelBackend;
    private static HttpServer publishingBackend;

    @LocalServerPort
    private int gatewayPort;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @DynamicPropertySource
    static void serviceUrls(DynamicPropertyRegistry registry) {
        startBackends();
        registry.add("gateway.services.authentication-url",
                () -> baseUrl(authenticationBackend));
        registry.add("gateway.services.discovery-url",
                () -> baseUrl(discoveryBackend));
        registry.add("gateway.services.visit-travel-url",
                () -> baseUrl(visitTravelBackend));
        registry.add("gateway.services.publishing-moderation-url",
                () -> baseUrl(publishingBackend));
    }

    @BeforeAll
    static void resetCapturedHeaders() {
        publishingUserId.set(null);
        publishingAuthorization.set(null);
        visitAuthorization.set(null);
    }

    @AfterAll
    static void stopBackends() {
        stop(authenticationBackend);
        stop(discoveryBackend);
        stop(visitTravelBackend);
        stop(publishingBackend);
    }

    @Test
    void routesPublicAuthenticationRequestWithoutJwt() throws Exception {
        HttpResponse<String> response = send("/auth/validate", null);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("authentication|/auth/validate"));
    }

    @Test
    void routesContentDiscoveryAndVisitRequestsWithJwt() throws Exception {
        String token = token();
        HttpResponse<String> discovery = send("/api/places/5", token);
        HttpResponse<String> visits =
                send("/api/visits/history?userId=999&page=0", token);
        HttpResponse<String> programs =
                send("/api/travel-programs/my?userId=999", token);

        assertEquals(200, discovery.statusCode());
        assertTrue(discovery.body().startsWith("discovery|/api/places/5"));
        assertEquals(200, visits.statusCode());
        assertEquals(
                "visit-travel|/api/visits/history?page=0&userId=12",
                visits.body());
        assertEquals("Bearer " + token, visitAuthorization.get());
        assertEquals(200, programs.statusCode());
        assertTrue(programs.body().startsWith("visit-travel|/api/travel-programs/my"));
    }

    @Test
    void routesPublishingAndInjectsVerifiedUserId() throws Exception {
        String publisherToken = token("PUBLISHER");
        HttpResponse<String> response =
                send("/api/submissions/me", publisherToken);

        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("publishing|/api/submissions/me"));
        assertEquals("12", publishingUserId.get());
        assertEquals("Bearer " + publisherToken, publishingAuthorization.get());

        String adminToken = token("ADMIN");
        HttpResponse<String> moderation =
                send("/api/moderation/pending", adminToken);

        assertEquals(200, moderation.statusCode());
        assertTrue(moderation.body().startsWith("publishing|/api/moderation/pending"));
        assertEquals("Bearer " + adminToken, publishingAuthorization.get());
    }

    @Test
    void rejectsRequestsWithoutValidJwt() throws Exception {
        HttpResponse<String> withoutToken = send("/api/visits/history", null);
        HttpResponse<String> invalidToken =
                send("/api/submissions/me", "not-a-valid-token");

        assertEquals(401, withoutToken.statusCode());
        assertEquals(401, invalidToken.statusCode());
    }

    @Test
    void allowsCorsPreflightFromConfiguredFrontend() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + gatewayPort + "/api/places/5"))
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response =
                HttpClient.newHttpClient().send(
                        request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals(
                "http://localhost:5173",
                response.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
    }

    private HttpResponse<String> send(String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + gatewayPort + path))
                .GET();
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return HttpClient.newHttpClient().send(
                request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String token() {
        return token("USER");
    }

    private String token(String role) {
        Instant now = Instant.now();
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject("user@example.com")
                .claim("userId", 12L)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(60)))
                .signWith(key)
                .compact();
    }

    private static void startBackends() {
        try {
            authenticationBackend = backend("authentication");
            discoveryBackend = backend("discovery");
            visitTravelBackend = backend("visit-travel");
            publishingBackend = backend("publishing");
        } catch (IOException ex) {
            stop(authenticationBackend);
            stop(discoveryBackend);
            stop(visitTravelBackend);
            stop(publishingBackend);
            throw new IllegalStateException("Could not start gateway test backends", ex);
        }
    }

    private static HttpServer backend(String serviceName) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> respond(exchange, serviceName));
        server.start();
        return server;
    }

    private static void respond(HttpExchange exchange, String serviceName)
            throws IOException {
        if ("publishing".equals(serviceName)) {
            publishingUserId.set(
                    exchange.getRequestHeaders().getFirst("X-User-Id"));
            publishingAuthorization.set(
                    exchange.getRequestHeaders().getFirst("Authorization"));
        }
        if ("visit-travel".equals(serviceName)) {
            visitAuthorization.set(
                    exchange.getRequestHeaders().getFirst("Authorization"));
        }
        String query = exchange.getRequestURI().getRawQuery();
        String body = serviceName + "|" + exchange.getRequestURI().getPath()
                + (query == null ? "" : "?" + query);
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    private static String baseUrl(HttpServer server) {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static void stop(HttpServer server) {
        if (server != null) {
            server.stop(0);
        }
    }
}
