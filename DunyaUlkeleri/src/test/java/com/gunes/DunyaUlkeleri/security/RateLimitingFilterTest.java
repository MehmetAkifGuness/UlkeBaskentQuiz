package com.gunes.DunyaUlkeleri.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.filter.ForwardedHeaderFilter;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RateLimitingFilterTest {
    @Test
    void limitsLoginAttemptsPerIpWithoutBlockingOtherIps() throws Exception {
        RateLimitingFilter filter = new RateLimitingFilter(new ObjectMapper().findAndRegisterModules());

        for (int i = 0; i < 10; i++) {
            assertEquals(200, request(filter, "/api/auth/login", "192.0.2.1").getStatus());
        }
        assertEquals(429, request(filter, "/api/auth/login", "192.0.2.1").getStatus());
        assertEquals(200, request(filter, "/api/auth/login", "192.0.2.2").getStatus());
    }

    @Test
    void limitsRegistrationPerIp() throws Exception {
        RateLimitingFilter filter = new RateLimitingFilter(new ObjectMapper().findAndRegisterModules());

        for (int i = 0; i < 10; i++) {
            assertEquals(200, request(filter, "/api/auth/register", "192.0.2.1").getStatus());
        }
        assertEquals(429, request(filter, "/api/auth/register", "192.0.2.1").getStatus());
    }

    @Test
    void forwardedClientIpsHaveSeparateLimitsBehindProxy() throws Exception {
        RateLimitingFilter filter = new RateLimitingFilter(new ObjectMapper().findAndRegisterModules());
        ForwardedHeaderFilter proxyHeaders = new ForwardedHeaderFilter();

        for (int i = 0; i < 10; i++) {
            assertEquals(200, proxiedRequest(proxyHeaders, filter, "192.0.2.1").getStatus());
        }
        assertEquals(429, proxiedRequest(proxyHeaders, filter, "192.0.2.1").getStatus());
        assertEquals(200, proxiedRequest(proxyHeaders, filter, "192.0.2.2").getStatus());
    }

    private MockHttpServletResponse request(
            RateLimitingFilter filter, String path, String ip) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", path);
        request.setRemoteAddr(ip);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    private MockHttpServletResponse proxiedRequest(
            ForwardedHeaderFilter proxyHeaders, RateLimitingFilter filter, String clientIp)
            throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.setRemoteAddr("172.20.0.5");
        request.addHeader("X-Forwarded-For", clientIp);
        MockHttpServletResponse response = new MockHttpServletResponse();
        proxyHeaders.doFilter(request, response,
                (forwardedRequest, forwardedResponse) -> filter.doFilter(
                        forwardedRequest, forwardedResponse, new MockFilterChain()));
        return response;
    }
}
