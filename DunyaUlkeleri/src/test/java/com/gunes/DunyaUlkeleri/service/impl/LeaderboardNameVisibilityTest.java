package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.config.UserAvatarProperties;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.security.JwtUtil;
import com.gunes.DunyaUlkeleri.service.LeagueService;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import com.gunes.DunyaUlkeleri.util.league.LeagueTier;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LeaderboardNameVisibilityTest {
    @Test
    void verifiedPlayerCanOptInAndBackOut() {
        UserRepository users = mock(UserRepository.class);
        User player = new User();
        player.setUsername("oyuncu");
        player.setVerified(true);
        when(users.findByUsername("oyuncu")).thenReturn(Optional.of(player));
        UserServiceImpl service = service(users);

        assertTrue(service.updateLeaderboardNameVisibility("oyuncu", true)
                .isShowUsernameOnLeaderboard());
        assertTrue(player.isShowUsernameOnLeaderboard());
        assertTrue(service.updateLeaderboardAvatarVisibility("oyuncu", true)
                .isShowAvatarOnLeaderboard());
        assertFalse(service.updateLeaderboardNameVisibility("oyuncu", false)
                .isShowUsernameOnLeaderboard());
        assertFalse(player.isShowUsernameOnLeaderboard());
        assertFalse(player.isShowAvatarOnLeaderboard());
    }

    @Test
    void photoCannotBePublishedWithoutNameConsent() {
        UserRepository users = mock(UserRepository.class);
        User player = new User();
        player.setUsername("oyuncu");
        player.setVerified(true);
        when(users.findByUsername("oyuncu")).thenReturn(Optional.of(player));

        assertThrows(AppException.class,
                () -> service(users).updateLeaderboardAvatarVisibility("oyuncu", true));
        assertFalse(player.isShowAvatarOnLeaderboard());
    }

    @Test
    void guestCannotPublishAName() {
        UserRepository users = mock(UserRepository.class);
        User guest = new User();
        guest.setUsername("guest");
        guest.setGuest(true);
        when(users.findByUsername("guest")).thenReturn(Optional.of(guest));

        assertThrows(AppException.class,
                () -> service(users).updateLeaderboardNameVisibility("guest", true));
        assertFalse(guest.isShowUsernameOnLeaderboard());
    }

    private static UserServiceImpl service(UserRepository users) {
        LeagueService leagues = mock(LeagueService.class);
        when(leagues.tierOf(anyInt())).thenReturn(LeagueTier.BRONZE);
        return new UserServiceImpl(users, mock(GameSessionRepository.class),
                mock(UserAvatarProperties.class), mock(JwtUtil.class), leagues);
    }
}
