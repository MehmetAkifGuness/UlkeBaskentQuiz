package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GoogleTokenVerifierTest {
    @Test
    void unconfiguredVerifierRejectsGoogleLogin() {
        var verifier = new GoogleTokenVerifier("");

        AppException error = assertThrows(AppException.class, () -> verifier.verify("token"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatus());
    }

    @Test
    void emptyTokenIsRejectedBeforeContactingGoogle() {
        var verifier = new GoogleTokenVerifier("client.apps.googleusercontent.com");

        AppException error = assertThrows(AppException.class, () -> verifier.verify(" "));
        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatus());
    }
}
