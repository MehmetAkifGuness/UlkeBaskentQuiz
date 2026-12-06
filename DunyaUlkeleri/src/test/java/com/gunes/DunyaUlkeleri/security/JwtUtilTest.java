package com.gunes.DunyaUlkeleri.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtUtilTest {

    @Test
    void tokenContainsSessionIdentifier() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "12345678901234567890123456789012");

        String token = jwtUtil.generateToken("test-user", "current-session");

        assertEquals("current-session", jwtUtil.extractTokenId(token));
    }
}
