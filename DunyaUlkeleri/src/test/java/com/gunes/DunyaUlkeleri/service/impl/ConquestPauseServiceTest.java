package com.gunes.DunyaUlkeleri.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.gunes.DunyaUlkeleri.dto.request.StartConquestGameRequest;
import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestGameStatus;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.mapper.ConquestSessionStateMapper;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;

class ConquestPauseServiceTest {

    @Test
    void gameCanPauseAgainAfterReturningFromLobby() {
        ConquestSessionStore store = mock(ConquestSessionStore.class);
        ConquestRoundScheduler scheduler = mock(ConquestRoundScheduler.class);
        ConquestGameSession session = new ConquestGameSession();
        session.setSessionId("session-1");
        session.setHostPlayerId("player-1");
        session.setStatus(ConquestGameStatus.STARTED);
        session.setPauseUsed(true);
        ConquestPlayer player = new ConquestPlayer();
        player.setPlayerId("player-1");
        session.addPlayer(player);
        when(store.requireById("session-1")).thenReturn(session);
        StartConquestGameRequest request = new StartConquestGameRequest();
        request.setSessionId("session-1");
        request.setPlayerId("player-1");

        new ConquestPauseService(store, scheduler, mock(ConquestSessionStateMapper.class)).pauseGame(request);

        assertEquals(ConquestGameStatus.PAUSED, session.getStatus());
        verify(scheduler).clear("session-1");
    }
}
