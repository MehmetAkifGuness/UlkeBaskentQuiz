package com.gunes.DunyaUlkeleri.service.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Component
public class GoogleTokenVerifier {
    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${auth.google.client-ids:}") String clientIds) {
        List<String> audiences = Arrays.stream(clientIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
        verifier = audiences.isEmpty() ? null : new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(audiences)
                .build();
    }

    public GoogleIdentity verify(String idToken) {
        if (verifier == null) {
            throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "GOOGLE_LOGIN_UNAVAILABLE",
                    "Google ile giriş henüz yapılandırılmadı.");
        }
        if (idToken == null || idToken.isBlank()) {
            throw AppException.unauthorized("GOOGLE_TOKEN_INVALID", "Geçersiz Google oturumu.");
        }
        try {
            GoogleIdToken verified = verifier.verify(idToken);
            if (verified == null) {
                throw AppException.unauthorized("GOOGLE_TOKEN_INVALID", "Geçersiz Google oturumu.");
            }
            var payload = verified.getPayload();
            String subject = payload.getSubject();
            String email = payload.getEmail();
            if (subject == null || subject.isBlank() || email == null
                    || email.indexOf('@') < 1 || email.indexOf('@') == email.length() - 1
                    || !Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw AppException.unauthorized("GOOGLE_EMAIL_UNVERIFIED",
                        "Google e-posta adresi doğrulanmamış.");
            }
            return new GoogleIdentity(subject, email.trim().toLowerCase(Locale.ROOT));
        } catch (IOException | GeneralSecurityException error) {
            throw new AppException(HttpStatus.SERVICE_UNAVAILABLE, "GOOGLE_VERIFICATION_FAILED",
                    "Google oturumu şu anda doğrulanamadı.");
        } catch (IllegalArgumentException error) {
            throw AppException.unauthorized("GOOGLE_TOKEN_INVALID", "Geçersiz Google oturumu.");
        }
    }

    public record GoogleIdentity(String subject, String email) {
    }
}
