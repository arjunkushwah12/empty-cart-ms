package com.emptycart.platform.security;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.*;

class JsonSecurityErrorHandlerTest {

    private final JsonSecurityErrorHandler handler = new JsonSecurityErrorHandler();

    @Test
    void unauthorizedReturnsJsonWithRequestId() throws Exception {
        MDC.put("correlationId", "test-12345678");
        try {
            MockHttpServletResponse response = new MockHttpServletResponse();
            handler.commence(new MockHttpServletRequest("GET", "/api/v1/x"), response,
                    new BadCredentialsException("no token"));
            assertEquals(401, response.getStatus());
            assertTrue(response.getContentAsString().contains("\"requestId\":\"test-12345678\""));
        } finally {
            MDC.remove("correlationId");
        }
    }
}