package com.gunes.DunyaUlkeleri.service.impl;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import com.gunes.DunyaUlkeleri.entity.*;
import com.gunes.DunyaUlkeleri.repository.*;

class MultiplayerRecoveryServiceTest {
    @Test
    void restartRestoresOnlyRunningTimersAndWaitingMatchmakingRooms() {
        var jdbc = mock(JdbcTemplate.class);
        var duels = mock(DuelSessionStore.class);
        var conquests = mock(ConquestSessionStore.class);
        var duelQueue = mock(DuelQuickMatchQueue.class);
        var conquestQueue = mock(ConquestQuickMatchQueue.class);
        var duelTimers = mock(DuelRoundScheduler.class);
        var conquestTimers = mock(ConquestRoundScheduler.class);
        when(jdbc.queryForList(contains("duel_sessions"), eq(String.class))).thenReturn(List.of("d1", "d2"));
        when(jdbc.queryForList(contains("conquest_sessions"), eq(String.class))).thenReturn(List.of("c1", "c2", "c3"));
        var duel = new DuelGameSession(); duel.setStatus(DuelGameStatus.STARTED);
        var waiting = new DuelGameSession(); waiting.setStatus(DuelGameStatus.WAITING);
        waiting.setQuickMatch(true); waiting.setMatchmakingKey("duel-key");
        when(duels.requireById("d1")).thenReturn(duel);
        when(duels.requireById("d2")).thenReturn(waiting);
        var conquest = new ConquestGameSession(); conquest.setStatus(ConquestGameStatus.STARTED);
        var paused = new ConquestGameSession(); paused.setStatus(ConquestGameStatus.PAUSED);
        var waitingConquest = new ConquestGameSession(); waitingConquest.setStatus(ConquestGameStatus.WAITING);
        waitingConquest.setQuickMatch(true); waitingConquest.setMatchmakingKey("conquest-key");
        when(conquests.requireById("c1")).thenReturn(conquest);
        when(conquests.requireById("c2")).thenReturn(paused);
        when(conquests.requireById("c3")).thenReturn(waitingConquest);

        new MultiplayerRecoveryService(jdbc, duels, conquests, duelQueue, conquestQueue, duelTimers, conquestTimers).recover();

        verify(duelTimers).reschedule(duel);
        verify(conquestTimers).reschedule(conquest);
        verify(conquestTimers, never()).reschedule(paused);
        verify(duelQueue).putWaitingSessionId("duel-key", "d2");
        verify(conquestQueue).putWaitingSessionId("conquest-key", "c3");
    }
}
