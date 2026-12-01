package com.turathna.gateway.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class GatewayIdentityRequestWrapperTest {

    @Test
    void replacesClientSuppliedIdentityHeader() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/submissions");
        request.addHeader("X-User-Id", "999");
        GatewayIdentityRequestWrapper wrapped =
                new GatewayIdentityRequestWrapper(request, 12);

        assertEquals("12", wrapped.getHeader("X-User-Id"));
        assertEquals(
                java.util.List.of("12"),
                Collections.list(wrapped.getHeaders("X-User-Id")));
        assertTrue(Collections.list(wrapped.getHeaderNames())
                .stream()
                .anyMatch("X-User-Id"::equalsIgnoreCase));
    }
}
