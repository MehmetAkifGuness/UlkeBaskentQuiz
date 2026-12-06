package com.gunes.DunyaUlkeleri.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.repository.UserRepository;

import jakarta.servlet.FilterChain;

class JwtAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void replacedSessionCannotAccessApi() throws Exception {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");
        String oldToken = jwtUtil.generateToken("test-user", "old-session");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findActiveTokenIdByUsername("test-user"))
                .thenReturn(Optional.of("new-session"));
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil, repository, new ObjectMapper().findAndRegisterModules(), new LegacyClientSupport(""));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/user/profile");
        request.addHeader("Authorization", "Bearer " + oldToken);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(401, response.getStatus());
        verifyNoInteractions(chain);
    }

    @Test
    void currentSessionCanAccessApi() throws Exception {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");
        String token = jwtUtil.generateToken("test-user", "current-session");
        UserRepository repository = mock(UserRepository.class);
        when(repository.findActiveTokenIdByUsername("test-user"))
                .thenReturn(Optional.of("current-session"));
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtUtil, repository, new ObjectMapper().findAndRegisterModules(), new LegacyClientSupport(""));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/user/profile");
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        verify(chain).doFilter(request, response);
    }

    @Test
    void legacyTokenWorksOnlyUntilAccountLogsInAgain() throws Exception {
        JwtUtil jwtUtil = mock(JwtUtil.class);
        when(jwtUtil.extractUsername("legacy-token")).thenReturn("test-user");
        when(jwtUtil.validateToken("legacy-token", "test-user")).thenReturn(true);
        UserRepository repository = mock(UserRepository.class);
        when(repository.findActiveTokenIdByUsername("test-user"))
                .thenReturn(Optional.empty(), Optional.of("new-session"));
        when(repository.existsByUsername("test-user")).thenReturn(true);
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
                jwtUtil, repository, new ObjectMapper().findAndRegisterModules(),
                new LegacyClientSupport("2999-01-01T00:00:00Z"));

        MockHttpServletRequest firstRequest = new MockHttpServletRequest("GET", "/api/user/profile");
        firstRequest.addHeader("Authorization", "Bearer legacy-token");
        MockHttpServletResponse firstResponse = new MockHttpServletResponse();
        FilterChain firstChain = mock(FilterChain.class);
        filter.doFilter(firstRequest, firstResponse, firstChain);
        assertEquals(200, firstResponse.getStatus());
        verify(firstChain).doFilter(firstRequest, firstResponse);

        SecurityContextHolder.clearContext();
        MockHttpServletRequest secondRequest = new MockHttpServletRequest("GET", "/api/user/profile");
        secondRequest.addHeader("Authorization", "Bearer legacy-token");
        MockHttpServletResponse secondResponse = new MockHttpServletResponse();
        FilterChain secondChain = mock(FilterChain.class);
        filter.doFilter(secondRequest, secondResponse, secondChain);
        assertEquals(401, secondResponse.getStatus());
        verifyNoInteractions(secondChain);
    }
}
