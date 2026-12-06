package com.gunes.DunyaUlkeleri.service.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.gunes.DunyaUlkeleri.entity.GameSession;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;

class GameSessionCleanupServiceTest {

    @Test
    void startingNewGameDeletesAbandonedSessions() {
        GameSessionRepository repository = mock(GameSessionRepository.class);
        User user = new User();
        GameSession abandoned = new GameSession();
        abandoned.setUser(user);
        when(repository.findByUserAndIsFinishedFalse(user)).thenReturn(List.of(abandoned));

        new GameSessionCleanupService(repository).abandonUnfinishedSessions(user);

        verify(repository).deleteAll(List.of(abandoned));
    }
}
