package com.turathna.gateway.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

final class GatewayIdentityRequestWrapper extends HttpServletRequestWrapper {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final String userId;

    GatewayIdentityRequestWrapper(HttpServletRequest request, long userId) {
        super(request);
        this.userId = Long.toString(userId);
    }

    @Override
    public String getHeader(String name) {
        if (USER_ID_HEADER.equalsIgnoreCase(name)) {
            return userId;
        }
        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name) {
        if (USER_ID_HEADER.equalsIgnoreCase(name)) {
            return Collections.enumeration(List.of(userId));
        }
        return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames() {
        Enumeration<String> headerNames = super.getHeaderNames();
        List<String> names = headerNames == null
                ? new ArrayList<>()
                : Collections.list(headerNames);
        if (names.stream().noneMatch(USER_ID_HEADER::equalsIgnoreCase)) {
            names.add(USER_ID_HEADER);
        }
        return Collections.enumeration(names);
    }
}
