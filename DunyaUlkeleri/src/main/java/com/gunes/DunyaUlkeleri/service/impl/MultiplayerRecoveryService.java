package com.gunes.DunyaUlkeleri.service.impl;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.gunes.DunyaUlkeleri.entity.ConquestGameStatus;
import com.gunes.DunyaUlkeleri.entity.DuelGameStatus;
import com.gunes.DunyaUlkeleri.repository.ConquestQuickMatchQueue;
import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.repository.DuelQuickMatchQueue;
import com.gunes.DunyaUlkeleri.repository.DuelSessionStore;

import lombok.RequiredArgsConstructor;

@Service
@ConditionalOnProperty(name = "app.multiplayer.persistence.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class MultiplayerRecoveryService {
    private final JdbcTemplate jdbc;
    private final DuelSessionStore duels;
    private final ConquestSessionStore conquests;
    private final DuelQuickMatchQueue duelQueue;
    private final ConquestQuickMatchQueue conquestQueue;
    private final DuelRoundScheduler duelScheduler;
    private final ConquestRoundScheduler conquestScheduler;

    @EventListener(ApplicationReadyEvent.class)
    public void recover() {
        for (String id : jdbc.queryForList("SELECT session_id FROM duel_sessions WHERE archived=false "
                + "AND status IN ('WAITING','STARTED')", String.class)) {
            var session = duels.requireById(id);
            if (session.getStatus() == DuelGameStatus.STARTED) duelScheduler.reschedule(session);
            else if (session.isQuickMatch()) duelQueue.putWaitingSessionId(session.getMatchmakingKey(), id);
        }
        for (String id : jdbc.queryForList("SELECT session_id FROM conquest_sessions WHERE archived=false "
                + "AND status IN ('WAITING','STARTED','PAUSED')", String.class)) {
            var session = conquests.requireById(id);
            if (session.getStatus() == ConquestGameStatus.STARTED) conquestScheduler.reschedule(session);
            else if (session.getStatus() == ConquestGameStatus.WAITING && session.isQuickMatch()) {
                conquestQueue.putWaitingSessionId(session.getMatchmakingKey(), id);
            }
        }
    }
}
