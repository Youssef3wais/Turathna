package com.turathna.gateway.routing;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class RouteConfig {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ID_PARAM = "userId";

    @Bean
    public RouterFunction<ServerResponse> authRoute(
            @Value("${gateway.services.authentication-url:${turathna.services.authentication:http://localhost:8081}}") String serviceUrl) {
        return route("authentication")
                .route(path("/auth/**"), http())
                .before(uri(serviceUrl))
                // /auth/validate reads the Authorization header, so it is kept here.
                .before(request -> ServerRequest.from(request)
                        .headers(headers -> headers.remove(USER_ID_HEADER))
                        .build())
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> discoveryRoute(
            @Value("${gateway.services.discovery-url:${turathna.services.content-discovery:http://localhost:8082}}") String serviceUrl) {
        return route("content-discovery")
                .route(path("/api/places/**", "/api/posts/**", "/api/citations/**"), http())
                .before(uri(serviceUrl))
                .before(RouteConfig::withTrustedIdentityHeader)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> travelRoute(
            @Value("${gateway.services.visit-travel-url:${turathna.services.visit-travel:http://localhost:8083}}") String serviceUrl) {
        return route("visit-travel")
                .route(path("/api/visits/**", "/api/travel-programs/**"), http())
                .before(uri(serviceUrl))
                .before(RouteConfig::withTrustedTravelIdentity)
                // This service identifies the caller by a userId query parameter.
                .before(RouteConfig::withTrustedUserIdParam)
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> publishingRoute(
            @Value("${gateway.services.publishing-moderation-url:${turathna.services.publishing-moderation:http://localhost:8084}}") String serviceUrl) {
        return route("publishing-moderation")
                .route(path("/api/submissions/**", "/api/moderation/**"), http())
                .before(uri(serviceUrl))
                .before(RouteConfig::withTrustedIdentityHeader)
                .build();
    }

    /** Drops client-supplied identity and the token, then adds the verified user id. */
    private static ServerRequest withTrustedIdentityHeader(ServerRequest request) {
        return withTrustedIdentityHeader(request, false);
    }

    /** Keeps the verified token so the travel service can authenticate independently. */
    private static ServerRequest withTrustedTravelIdentity(ServerRequest request) {
        return withTrustedIdentityHeader(request, true);
    }

    private static ServerRequest withTrustedIdentityHeader(
            ServerRequest request, boolean preserveAuthorization) {
        Long userId = currentUserId();
        return ServerRequest.from(request)
                .headers(headers -> {
                    if (!preserveAuthorization) {
                        headers.remove(HttpHeaders.AUTHORIZATION);
                    }
                    headers.remove(USER_ID_HEADER);
                    if (userId != null) {
                        headers.set(USER_ID_HEADER, userId.toString());
                    }
                })
                .build();
    }


    private static ServerRequest withTrustedUserIdParam(ServerRequest request) {
        Long userId = currentUserId();
        return ServerRequest.from(request)
                .params(params -> {
                    params.remove(USER_ID_PARAM);
                    if (userId != null) {
                        params.add(USER_ID_PARAM, userId.toString());
                    }
                })
                .build();
    }

    private static Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof Long id
                ? id
                : null;
    }
}
