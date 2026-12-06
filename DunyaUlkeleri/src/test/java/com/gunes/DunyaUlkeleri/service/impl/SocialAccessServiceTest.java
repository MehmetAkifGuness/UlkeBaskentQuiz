package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SocialAccessServiceTest {
    @Test
    void verifiedLegacyAccountCanUseRankedAndOnlineFeatures() {
        UserRepository users = mock(UserRepository.class);
        User legacy = new User();
        legacy.setUsername("legacy");
        legacy.setVerified(true);
        when(users.findByUsername("legacy")).thenReturn(Optional.of(legacy));

        assertDoesNotThrow(() -> new SocialAccessService(users).requireAllowed("legacy"));
    }

    @Test
    void guestAccountCannotUseOnlineFeatures() {
        UserRepository users = mock(UserRepository.class);
        User guest = new User();
        guest.setGuest(true);
        guest.setVerified(true);
        when(users.findByUsername("guest")).thenReturn(Optional.of(guest));

        assertThrows(AppException.class,
                () -> new SocialAccessService(users).requireAllowed("guest"));
    }
}
