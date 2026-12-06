package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.security.JwtUtil;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class GoogleAuthServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final GoogleTokenVerifier verifier = mock(GoogleTokenVerifier.class);
    private final JwtUtil jwt = mock(JwtUtil.class);
    private final GoogleAuthService service = new GoogleAuthService(users, verifier, jwt);

    @Test
    void verifiedGoogleEmailLinksExistingAccountWithoutLosingProgress() {
        User existing = new User();
        existing.setUsername("olderPlayer");
        existing.setEmail("Player@Example.Test");
        existing.setTotalGamesPlayed(12);
        when(verifier.verify("google-token")).thenReturn(
                new GoogleTokenVerifier.GoogleIdentity("google-sub", "player@example.test"));
        when(users.findByGoogleSubject("google-sub")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("player@example.test")).thenReturn(Optional.of(existing));
        when(jwt.generateToken(eq("olderPlayer"), anyString())).thenReturn("app-token");

        var response = service.login("google-token");

        assertEquals("olderPlayer", response.getUsername());
        assertEquals("app-token", response.getToken());
        assertEquals("google-sub", existing.getGoogleSubject());
        assertEquals(12, existing.getTotalGamesPlayed());
        assertTrue(existing.isVerified());
    }

    @Test
    void conflictingGoogleSubjectCannotTakeOverExistingAccount() {
        User existing = new User();
        existing.setEmail("player@example.test");
        existing.setGoogleSubject("other-sub");
        when(verifier.verify("google-token")).thenReturn(
                new GoogleTokenVerifier.GoogleIdentity("google-sub", "player@example.test"));
        when(users.findByGoogleSubject("google-sub")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("player@example.test")).thenReturn(Optional.of(existing));

        assertThrows(AppException.class, () -> service.login("google-token"));
        verify(jwt, never()).generateToken(anyString(), anyString());
    }

    @Test
    void invalidGoogleTokenCannotCreateAccount() {
        when(verifier.verify("bad-token")).thenThrow(
                AppException.unauthorized("GOOGLE_TOKEN_INVALID", "Geçersiz Google oturumu."));

        assertThrows(AppException.class, () -> service.login("bad-token"));
        verify(users, never()).save(any(User.class));
    }

    @Test
    void newGoogleAccountGetsVerifiedAppSession() {
        when(verifier.verify("google-token")).thenReturn(
                new GoogleTokenVerifier.GoogleIdentity("new-sub", "new@example.test"));
        when(users.findByGoogleSubject("new-sub")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("new@example.test")).thenReturn(Optional.empty());
        when(jwt.generateToken(anyString(), anyString())).thenReturn("app-token");

        var response = service.login("google-token");

        assertEquals("app-token", response.getToken());
        var saved = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("new-sub", saved.getValue().getGoogleSubject());
        assertEquals("new@example.test", saved.getValue().getEmail());
        assertTrue(saved.getValue().isVerified());
        assertFalse(saved.getValue().isGuest());
        assertTrue(saved.getValue().getUsername().length() <= 20);
    }
}
