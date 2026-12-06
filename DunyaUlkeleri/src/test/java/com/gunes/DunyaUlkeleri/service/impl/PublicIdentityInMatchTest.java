package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.DuelGameSession;
import com.gunes.DunyaUlkeleri.entity.DuelGameStatus;
import com.gunes.DunyaUlkeleri.entity.DuelPlayer;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.mapper.impl.ConquestSessionStateMapperImpl;
import com.gunes.DunyaUlkeleri.mapper.impl.DuelSessionStateMapperImpl;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PublicIdentityInMatchTest {
    @Test
    void duelHidesPlayerNamesInBroadcast() {
        UserRepository users = users();
        DuelGameSession session = new DuelGameSession();
        session.setStatus(DuelGameStatus.FINISHED);
        session.setPlayers(List.of(
                new DuelPlayer("child-id", "childLogin", 5, true),
                new DuelPlayer("adult-id", "adultLogin", 1, true)));

        var state = new DuelSessionStateMapperImpl(users).toStateDto(session, null);

        assertEquals("Kaşif 1", state.getPlayers().get(0).getUsername());
        assertEquals("Kaşif 2", state.getPlayers().get(1).getUsername());
        assertEquals("Kaşif 1", state.getWinnerUsername());
    }

    @Test
    void conquestHidesPlayerNamesInBroadcastState() {
        UserRepository users = users();
        ConquestPlayer child = new ConquestPlayer();
        child.setPlayerId("child-id");
        child.setUsername("childLogin");
        ConquestPlayer adult = new ConquestPlayer();
        adult.setPlayerId("adult-id");
        adult.setUsername("adultLogin");
        ConquestGameSession session = new ConquestGameSession();
        session.setPlayers(List.of(child, adult));

        var state = new ConquestSessionStateMapperImpl(users)
                .toStateDto(session, null, null, false);

        assertEquals("Kaşif 1", state.getPlayers().get(0).getUsername());
        assertEquals("Kaşif 2", state.getPlayers().get(1).getUsername());
    }

    private UserRepository users() {
        UserRepository users = mock(UserRepository.class);
        User child = new User();
        child.setUsername("childLogin");
        User adult = new User();
        adult.setUsername("adultLogin");
        when(users.findByUsername("childLogin")).thenReturn(Optional.of(child));
        when(users.findByUsername("adultLogin")).thenReturn(Optional.of(adult));
        return users;
    }
}
