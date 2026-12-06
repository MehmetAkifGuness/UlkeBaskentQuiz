package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.config.UserAvatarProperties;
import com.gunes.DunyaUlkeleri.security.JwtUtil;
import com.gunes.DunyaUlkeleri.service.LeagueService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class UserAccountDeletionTest {
    @Test
    void deletingAnAccountKeepsOtherAccountsAndTheirGameData() {
        UserRepository users = mock(UserRepository.class);
        GameSessionRepository games = mock(GameSessionRepository.class);
        User parent = new User();
        parent.setId(7);
        parent.setUsername("parent");
        User child = new User();
        child.setId(8);
        child.setUsername("child");
        when(users.findByUsername("parent")).thenReturn(Optional.of(parent));
        var service = new UserServiceImpl(users, games, mock(UserAvatarProperties.class),
                mock(JwtUtil.class), mock(LeagueService.class));

        service.deleteAccount("parent");

        verify(games).deleteByUser(parent);
        verify(users).delete(parent);
        verify(users, never()).delete(child);
    }
}
