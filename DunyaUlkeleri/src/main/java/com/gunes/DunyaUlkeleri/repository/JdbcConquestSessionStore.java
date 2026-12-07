package com.gunes.DunyaUlkeleri.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.repository.persistence.ConquestSessionPersistence;
import com.gunes.DunyaUlkeleri.repository.persistence.MultiplayerJdbcSupport;

import lombok.RequiredArgsConstructor;

@Repository
@Primary
@ConditionalOnProperty(name = "app.multiplayer.persistence.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class JdbcConquestSessionStore implements ConquestSessionStore {
    private final ConquestSessionPersistence persistence;
    private final Map<String, ConquestGameSession> sessions = new ConcurrentHashMap<>();

    private final Map<String, ConquestGameSession> committed = new ConcurrentHashMap<>();
    private final java.util.Set<String> recoveryRequired = ConcurrentHashMap.newKeySet();

    @Override
    public ConquestGameSession requireById(String sessionId) {
        String id = MultiplayerJdbcSupport.required(sessionId, "SESSION_ID_REQUIRED");
        var session = sessions.computeIfAbsent(id, key -> {
            var loaded = persistence.load(key);
            committed.put(key, persistence.snapshot(loaded));
            return loaded;
        });
        synchronized (session) {
            if (recoveryRequired.contains(id)) {
                restore(session);
                recoveryRequired.remove(id);
            }
        }
        return session;
    }

    @Override
    public ConquestGameSession requireByRoomCode(String roomCode) {
        return requireById(persistence.idByRoom(roomCode));
    }

    @Override
    public void save(ConquestGameSession session) {
        if (session == null) return;
        String id = MultiplayerJdbcSupport.required(session.getSessionId(), "SESSION_ID_REQUIRED");
        synchronized (session) {
            try {
                if (recoveryRequired.contains(id)) {
                    restore(session);
                    recoveryRequired.remove(id);
                    throw new org.springframework.dao.OptimisticLockingFailureException("Session recovered after failed write; retry operation");
                }
                var snapshot = persistence.snapshot(session);
                persistence.save(session);
                snapshot.setPersistenceVersion(session.getPersistenceVersion());
                committed.put(id, snapshot);
                sessions.put(id, session);
            } catch (RuntimeException error) {
                if (sessions.containsKey(id)) {
                    recoveryRequired.add(id);
                    try {
                        restore(session);
                        recoveryRequired.remove(id);
                    } catch (RuntimeException recoveryError) {
                        var snapshot = committed.get(id);
                        if (snapshot != null) copyInto(session, persistence.snapshot(snapshot));
                        if (error != recoveryError) error.addSuppressed(recoveryError);
                    }
                }
                throw error;
            }
        }
    }

    private void restore(ConquestGameSession session) {
        var durable = persistence.load(session.getSessionId());
        committed.put(session.getSessionId(), persistence.snapshot(durable));
        copyInto(session, durable);
    }

    private void copyInto(ConquestGameSession session, ConquestGameSession durable) {
        for (var player : durable.getPlayers()) {
            var runtime = session.getPlayer(player.getPlayerId());
            if (runtime != null) player.setConnected(runtime.isConnected());
        }
        org.springframework.beans.BeanUtils.copyProperties(durable, session);
    }

    @Override
    public void remove(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) return;
        persistence.remove(sessionId.trim());
        sessions.remove(sessionId.trim());
        committed.remove(sessionId.trim());
        recoveryRequired.remove(sessionId.trim());
    }

    @Override
    public boolean isRoomCodeTaken(String roomCode) { return persistence.roomTaken(roomCode); }
}
