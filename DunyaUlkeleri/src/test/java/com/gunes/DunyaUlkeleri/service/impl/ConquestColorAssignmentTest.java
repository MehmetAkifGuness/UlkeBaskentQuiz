package com.gunes.DunyaUlkeleri.service.impl;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.gunes.DunyaUlkeleri.dto.request.CreateConquestSessionRequest;
import com.gunes.DunyaUlkeleri.dto.request.JoinConquestSessionRequest;
import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestGameStatus;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.repository.ConquestPlayableCountryRepository;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.repository.InMemoryConquestQuickMatchQueue;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.ConquestRoundService;
import com.gunes.DunyaUlkeleri.service.LeagueService;

class ConquestColorAssignmentTest {

    @Test
    void roomCreationIgnoresClientColor() {
        ConquestSessionStore store = mock(ConquestSessionStore.class);
        ConquestRoomCodeAllocator allocator = mock(ConquestRoomCodeAllocator.class);
        ConquestPlayableCountryRepository countries = mock(ConquestPlayableCountryRepository.class);
        when(allocator.allocateUniqueRoomCode()).thenReturn("ABC123");
        when(countries.resolvePlayableIsoCodes("ALL")).thenReturn(List.of("TUR"));
        ConquestGameSession[] saved = new ConquestGameSession[1];
        org.mockito.Mockito.doAnswer(invocation -> {
            saved[0] = invocation.getArgument(0);
            return null;
        }).when(store).save(org.mockito.ArgumentMatchers.any());

        new ConquestSessionCreationService(store, allocator, countries).createSession(
                new CreateConquestSessionRequest("host", "#FF123456", "ALL"), false);

        String assigned = saved[0].getPlayers().get(0).getColorHex();
        assertTrue(ConquestPlayerColors.isPaletteColor(assigned));
        assertNotEquals("#FF123456", assigned);
    }

    @Test
    void joiningPlayerReceivesContrastingColorEvenWhenRequestMatchesHost() {
        ConquestSessionStore store = mock(ConquestSessionStore.class);
        ConquestGameSession session = new ConquestGameSession();
        session.setSessionId("session-1");
        session.setRoomCode("ABC123");
        session.setStatus(ConquestGameStatus.WAITING);
        ConquestPlayer host = new ConquestPlayer();
        host.setPlayerId("host-id");
        host.setUsername("host");
        host.setColorHex("#FFE53935");
        session.addPlayer(host);
        when(store.requireByRoomCode("ABC123")).thenReturn(session);

        new ConquestJoinService(store).joinSession(
                "ABC123", new JoinConquestSessionRequest("guest", host.getColorHex()));

        assertNotEquals(host.getColorHex(), session.getPlayers().get(1).getColorHex());
        assertTrue(ConquestPlayerColors.isPaletteColor(session.getPlayers().get(1).getColorHex()));
    }

    @Test
    void quickMatchIgnoresClientColorConflict() {
        ConquestSessionStore store = mock(ConquestSessionStore.class);
        InMemoryConquestQuickMatchQueue queue = new InMemoryConquestQuickMatchQueue();
        ConquestGameSession waiting = new ConquestGameSession();
        waiting.setSessionId("session-1");
        waiting.setRoomCode("ABC123");
        waiting.setStatus(ConquestGameStatus.WAITING);
        waiting.setQuickMatch(true);
        ConquestPlayer host = new ConquestPlayer();
        host.setPlayerId("host-id");
        host.setUsername("host");
        host.setColorHex("#FFE53935");
        waiting.addPlayer(host);
        queue.putWaitingSessionId("ALL|BRONZE", "session-1");
        when(store.requireById("session-1")).thenReturn(waiting);

        new ConquestQuickMatchService(
                store,
                queue,
                mock(ConquestRoundService.class),
                mock(ConquestSessionCreationService.class),
                mock(UserRepository.class),
                mock(LeagueService.class)
        ).quickMatch(new CreateConquestSessionRequest("guest", host.getColorHex(), "ALL"));

        assertNotEquals(host.getColorHex(), waiting.getPlayers().get(1).getColorHex());
        assertTrue(ConquestPlayerColors.isPaletteColor(waiting.getPlayers().get(1).getColorHex()));
    }
}
