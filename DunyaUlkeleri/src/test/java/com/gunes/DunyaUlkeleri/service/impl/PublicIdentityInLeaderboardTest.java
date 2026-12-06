package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.LeagueService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PublicIdentityInLeaderboardTest {
    @Test
    void categoryLeaderboardShowsViewerTheirOwnNameAndProtectsOtherPlayers() {
        GameSessionRepository sessions = mock(GameSessionRepository.class);
        UserRepository users = mock(UserRepository.class);
        LeagueService leagues = mock(LeagueService.class);
        User child = user("childLogin");
        User adult = user("adultLogin");
        when(users.findByUsername("childLogin")).thenReturn(Optional.of(child));
        when(users.findByUsername("adultLogin")).thenReturn(Optional.of(adult));
        when(sessions.findTop10ByCategoryOverallWithProfile(eq("Europe"),
                any(LocalDateTime.class), any(Pageable.class)))
                .thenReturn(List.of(
                        new Object[] {"childLogin", 100, 4, true},
                        new Object[] {"adultLogin", 80, 4, true}));

        var entries = new LeaderboardServiceImpl(sessions, users, leagues)
                .getCategoryLeaderboard("Europe", "MIXED", "childLogin");

        assertEquals("childLogin", entries.get(0).getUsername());
        assertEquals(1, entries.get(0).getAvatarId());
        assertFalse(entries.get(0).isHasCustomAvatar());
        assertTrue(entries.get(0).isCurrentUser());
        assertEquals("Kaşif 2", entries.get(1).getUsername());
        assertEquals(1, entries.get(1).getAvatarId());
        assertFalse(entries.get(1).isHasCustomAvatar());

        adult.setVerified(true);
        adult.setShowUsernameOnLeaderboard(true);
        var withConsent = new LeaderboardServiceImpl(sessions, users, leagues)
                .getCategoryLeaderboard("Europe", "MIXED", "childLogin");
        assertEquals("adultLogin", withConsent.get(1).getUsername());
        assertFalse(withConsent.get(1).isHasCustomAvatar());
    }

    @Test
    void leagueLeaderboardMasksPlayerNameAndPhoto() {
        GameSessionRepository sessions = mock(GameSessionRepository.class);
        UserRepository users = mock(UserRepository.class);
        LeagueService leagues = mock(LeagueService.class);
        User child = user("childLogin");
        when(users.findLeagueLeaderboard(any(Pageable.class))).thenReturn(List.of(child));
        when(users.findByUsername("adultLogin")).thenReturn(Optional.empty());

        var result = new LeaderboardServiceImpl(sessions, users, leagues)
                .getLeagueLeaderboard("adultLogin");

        assertEquals("Kaşif 1", result.getTopPlayers().get(0).getUsername());
        assertEquals(1, result.getTopPlayers().get(0).getAvatarId());
        assertFalse(result.getTopPlayers().get(0).isHasCustomAvatar());
    }

    private static User user(String username) {
        User user = new User();
        user.setUsername(username);
        user.setAvatarId(4);
        user.setCustomAvatar(new byte[] {1});
        return user;
    }
}
