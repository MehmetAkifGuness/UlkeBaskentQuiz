package com.gunes.DunyaUlkeleri.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.junit.jupiter.api.AfterEach;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.*;
import com.gunes.DunyaUlkeleri.repository.persistence.*;

class MultiplayerPersistenceTest {
    private EmbeddedDatabase database;
    private JdbcTemplate jdbc;
    private MultiplayerJdbcSupport support;
    private com.gunes.DunyaUlkeleri.service.LeagueService league;

    @BeforeEach
    void setup() {
        database = new EmbeddedDatabaseBuilder().setType(EmbeddedDatabaseType.H2)
                .setName(UUID.randomUUID().toString())
                .addScript("db/migration/common/V1__users_bootstrap.sql")
                .addScript("db/migration/common/V3__multiplayer_sessions.sql").build();
        jdbc = new JdbcTemplate(database);
        league = org.mockito.Mockito.mock(com.gunes.DunyaUlkeleri.service.LeagueService.class);
        support = new MultiplayerJdbcSupport(jdbc, new ObjectMapper().findAndRegisterModules(),
                new DataSourceTransactionManager(database), league);
        jdbc.update("INSERT INTO users(username) VALUES ('alice'), ('bob')");
    }

    @AfterEach
    void cleanup() { database.shutdown(); }

    @Test
    void duelReloadsPlayersPastRoundsOptionsAndAnswersWithDisconnectedPlayers() {
        var store = duelStore();
        DuelGameSession session = duel();
        store.save(session);
        session.setCurrentRound(round(2));
        store.save(session);

        DuelGameSession loaded = duelStore().requireByRoomCode(" abcd ");
        assertEquals(2, loaded.getCurrentRound().getRoundNumber());
        assertEquals(List.of("Paris", "Berlin"), loaded.getCurrentRound().getOptions());
        assertEquals(100, loaded.getPlayers().get(0).getScore());
        assertFalse(loaded.getPlayers().get(0).isConnected());
        assertEquals(2, count("duel_rounds"));
        assertEquals(4, count("duel_round_options"));
        assertEquals(2, count("duel_answers"));
        assertEquals("Paris", loaded.getCurrentRound().getSelectedByPlayerId().get("alice-id"));
        assertSame(loaded, duelStoreWith(loaded).requireById("duel-id"));
    }

    @Test
    void staleDuelWriteIsRejectedWithoutOverwritingScores() {
        var first = duelStore();
        first.save(duel());
        var second = duelStore();
        var stale = second.requireById("duel-id");
        var current = first.requireById("duel-id");
        current.getPlayer("alice-id").setScore(200);
        first.save(current);
        stale.getPlayer("alice-id").setScore(999);

        assertThrows(org.springframework.dao.OptimisticLockingFailureException.class, () -> second.save(stale));
        assertEquals(200, duelStore().requireById("duel-id").getPlayer("alice-id").getScore());
    }

    @Test
    void finishedResultAndScoresAreCommittedOnceAndRollbackTogetherOnFailure() {
        var store = duelStore();
        var session = duel();
        store.save(session);
        session.setStatus(DuelGameStatus.FINISHED);
        org.mockito.Mockito.doThrow(new IllegalStateException("league unavailable"))
                .when(league).applyMatchResult("alice", "bob");
        var failedSession = session;
        assertThrows(IllegalStateException.class, () -> store.save(failedSession));
        assertEquals("STARTED", jdbc.queryForObject("SELECT status FROM duel_sessions", String.class));
        assertSame(failedSession, store.requireById("duel-id"));
        assertEquals(DuelGameStatus.STARTED, failedSession.getStatus());
        org.mockito.Mockito.reset(league);
        session = duelStore().requireById("duel-id");
        session.setStatus(DuelGameStatus.FINISHED);
        store.save(session);
        store.save(session);
        org.mockito.Mockito.verify(league).applyMatchResult("alice", "bob");
    }

    @Test
    void failedWriteAndUnavailableDatabaseStillRestoreTheCanonicalObject() {
        var persistence = org.mockito.Mockito.spy(new DuelSessionPersistence(support));
        var store = new JdbcDuelSessionStore(persistence);
        var session = duel();
        store.save(session);
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("offline"))
                .when(persistence).load("duel-id");
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataAccessResourceFailureException("offline"))
                .when(persistence).save(session);
        session.setStatus(DuelGameStatus.FINISHED);
        session.getPlayer("alice-id").setScore(999);
        assertThrows(org.springframework.dao.DataAccessResourceFailureException.class, () -> store.save(session));
        assertEquals(DuelGameStatus.STARTED, session.getStatus());
        assertEquals(100, session.getPlayer("alice-id").getScore());
        // A caller queued on the same monitor may mutate again while recovery is still unavailable.
        session.getPlayer("alice-id").setScore(888);
        assertThrows(org.springframework.dao.DataAccessResourceFailureException.class, () -> store.save(session));
        assertEquals(100, session.getPlayer("alice-id").getScore());
    }

    @Test
    void departedLobbyPlayerDoesNotSuppressActualMatchRewards() {
        jdbc.update("INSERT INTO users(username) VALUES ('charlie')");
        var store = duelStore();
        var session = duel();
        session.setCurrentRound(null);
        session.setStatus(DuelGameStatus.WAITING);
        store.save(session);
        session.removePlayer("alice-id");
        store.save(session);
        session.addPlayer(new DuelPlayer("charlie-id", "charlie", 100, true));
        session.setStatus(DuelGameStatus.STARTED);
        store.save(session);
        session.setStatus(DuelGameStatus.FINISHED);
        store.save(session);
        org.mockito.Mockito.verify(league).applyMatchResult("charlie", "bob");
    }

    @Test
    void conquestReloadsOwnershipColorsAndReadyStateAndDeletesAtomically() {
        var store = conquestStore();
        var session = new ConquestGameSession();
        session.setSessionId("conquest-id");
        session.setRoomCode("EFGH");
        session.setStatus(ConquestGameStatus.STARTED);
        session.setCreatedAt(Instant.now());
        session.addPlayer(new ConquestPlayer("alice-id", "alice", "#123456",
                ConquestPlayerType.HUMAN, 100, 1, 3, true, true));
        session.setCurrentRound(new ConquestRound(1, "TR", "Türkiye", true, "alice-id", Instant.now(), Instant.now()));
        session.setPlayableIsoCodes(List.of("TR", "DE"));
        session.markCountryConquered("TR", session.getPlayer("alice-id"));
        store.save(session);

        var loaded = conquestStore().requireById("conquest-id");
        assertEquals("alice-id", loaded.getConqueredCountries().get("TR"));
        assertEquals("#123456", loaded.getConqueredCountryColors().get("TR"));
        assertTrue(loaded.getPlayer("alice-id").isReady());
        assertFalse(loaded.getPlayer("alice-id").isConnected());
        assertEquals(List.of("TR", "DE"), loaded.getPlayableIsoCodes());
        assertEquals(1, count("conquest_country_claims"));
        store.remove("conquest-id");
        assertFalse(conquestStore().isRoomCodeTaken("EFGH"));
        assertEquals(1, count("conquest_country_claims"));
        assertThrows(com.gunes.DunyaUlkeleri.util.exception.AppException.class,
                () -> conquestStore().requireById("conquest-id"));
    }

    private JdbcDuelSessionStore duelStore() { return new JdbcDuelSessionStore(new DuelSessionPersistence(support)); }
    private JdbcConquestSessionStore conquestStore() { return new JdbcConquestSessionStore(new ConquestSessionPersistence(support)); }
    private JdbcDuelSessionStore duelStoreWith(DuelGameSession session) {
        var store = duelStore();
        store.save(session);
        return store;
    }
    private int count(String table) { return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class); }
    private DuelGameSession duel() {
        var session = new DuelGameSession();
        session.setSessionId("duel-id");
        session.setRoomCode("ABCD");
        session.setStatus(DuelGameStatus.STARTED);
        session.setCreatedAt(Instant.now());
        session.addPlayer(new DuelPlayer("alice-id", "alice", 100, true));
        session.addPlayer(new DuelPlayer("bob-id", "bob", 0, true));
        session.setCurrentRound(round(1));
        return session;
    }
    private DuelRound round(int number) {
        var round = new DuelRound();
        round.setRoundNumber(number);
        round.setQuestionText("Fransa?");
        round.setOptions(List.of("Paris", "Berlin"));
        round.setCorrectAnswer("Paris");
        round.getSelectedByPlayerId().put("alice-id", "Paris");
        round.getTimeTakenMsByPlayerId().put("alice-id", 500L);
        round.getEarnedScoreByPlayerId().put("alice-id", 100);
        return round;
    }
}
