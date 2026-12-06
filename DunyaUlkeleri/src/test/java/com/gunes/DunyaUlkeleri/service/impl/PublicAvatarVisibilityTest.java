package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PublicAvatarVisibilityTest {
    @Test
    void photoIsVisibleOnlyToItsOwner() {
        UserRepository users = mock(UserRepository.class);
        User child = new User();
        child.setUsername("childLogin");
        child.setCustomAvatar(new byte[] {1, 2, 3});
        child.setCustomAvatarContentType("image/png");
        when(users.findByUsername("childLogin")).thenReturn(Optional.of(child));
        var service = new UserProfileQueryServiceImpl(users, mock(GameSessionRepository.class));

        AppException denied = assertThrows(AppException.class,
                () -> service.getCustomAvatarImage("childLogin", "other"));
        assertEquals("AVATAR_NOT_FOUND", denied.getCode());
        assertArrayEquals(new byte[] {1, 2, 3},
                service.getCustomAvatarImage("childLogin", "childLogin").bytes());
    }

    @Test
    void anotherPlayersPhotoIsPrivate() {
        UserRepository users = mock(UserRepository.class);
        User adult = new User();
        adult.setUsername("adultLogin");
        adult.setCustomAvatar(new byte[] {4});
        when(users.findByUsername("adultLogin")).thenReturn(Optional.of(adult));
        var service = new UserProfileQueryServiceImpl(users, mock(GameSessionRepository.class));

        AppException denied = assertThrows(AppException.class,
                () -> service.getCustomAvatarImage("adultLogin", "other"));
        assertEquals("AVATAR_NOT_FOUND", denied.getCode());
    }

    @Test
    void verifiedPlayerCanPublishPhotoAfterBothPermissions() {
        UserRepository users = mock(UserRepository.class);
        User player = new User();
        player.setUsername("player");
        player.setVerified(true);
        player.setShowUsernameOnLeaderboard(true);
        player.setShowAvatarOnLeaderboard(true);
        player.setCustomAvatar(new byte[] {4});
        when(users.findByUsername("player")).thenReturn(Optional.of(player));
        var service = new UserProfileQueryServiceImpl(users, mock(GameSessionRepository.class));

        assertTrue(PublicPlayerIdentity.hasPublicCustomAvatar(player));
        assertArrayEquals(new byte[] {4}, service.getCustomAvatarImage("player", "other").bytes());
        player.setShowUsernameOnLeaderboard(false);
        assertThrows(AppException.class, () -> service.getCustomAvatarImage("player", "other"));
    }
}
