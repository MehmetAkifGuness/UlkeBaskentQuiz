package com.gunes.DunyaUlkeleri.repository.persistence;

import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

import com.gunes.DunyaUlkeleri.entity.ConquestGameSession;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayer;
import com.gunes.DunyaUlkeleri.entity.ConquestPlayerType;
import com.gunes.DunyaUlkeleri.entity.ConquestRound;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ConquestSessionPersistence {
    private final MultiplayerJdbcSupport db;

    public ConquestGameSession snapshot(ConquestGameSession session) {
        var copy = db.decode(db.metadata(session, "finished"), ConquestGameSession.class);
        copy.setPersistenceVersion(session.getPersistenceVersion());
        return copy;
    }

    public void save(ConquestGameSession session) {
        String id = session.getSessionId();
        String metadata = db.metadata(session, "players", "currentRound", "conqueredCountries", "conqueredCountryColors", "finished");
        long next = db.save("conquest", id, session.getRoomCode(), session.getStatus().name(), metadata,
                session.getPersistenceVersion(), jdbc -> {
                    jdbc.update("UPDATE conquest_players SET active=false WHERE session_id=?", id);
                    for (int index = 0; index < session.getPlayers().size(); index++) {
                        ConquestPlayer p = session.getPlayers().get(index);
                        String role = p.getPlayerId().equals(session.getHostPlayerId()) ? "HOST" : "PARTICIPANT";
                        boolean entered = session.getStatus() != com.gunes.DunyaUlkeleri.entity.ConquestGameStatus.WAITING;
                        if (jdbc.update("UPDATE conquest_players SET color_hex=?,score=?,conquered_count=?,remaining_lives=?,ready=?,"
                                + "player_order=?,role_code=?,entered_match=(entered_match OR ?),active=true WHERE session_id=? AND player_id=?", p.getColorHex(), p.getScore(),
                                p.getConqueredCount(), p.getRemainingLives(), p.isReady(), index, role, entered, id, p.getPlayerId()) == 0) {
                            jdbc.update("INSERT INTO conquest_players(session_id,player_id,user_id,username,color_hex,player_type,score,"
                                    + "conquered_count,remaining_lives,ready,player_order,role_code,entered_match) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)", id, p.getPlayerId(),
                                    p.getType() == ConquestPlayerType.HUMAN ? db.userId(p.getUsername()) : null,
                                    p.getUsername(), p.getColorHex(), p.getType().name(), p.getScore(), p.getConqueredCount(),
                                    p.getRemainingLives(), p.isReady(), index, role, entered);
                        }
                    }
                    ConquestRound round = session.getCurrentRound();
                    if (round != null) {
                        String roundMetadata = db.metadata(round);
                        if (jdbc.update("UPDATE conquest_rounds SET metadata=? WHERE session_id=? AND round_number=?",
                                roundMetadata, id, round.getRoundNumber()) == 0) {
                            jdbc.update("INSERT INTO conquest_rounds VALUES (?,?,?)", id, round.getRoundNumber(), roundMetadata);
                        }
                    }
                    for (var claim : session.getConqueredCountries().entrySet()) {
                        String color = session.getConqueredCountryColors().get(claim.getKey());
                        if (jdbc.update("UPDATE conquest_country_claims SET player_id=?,color_hex=? WHERE session_id=? AND iso_code=?",
                                claim.getValue(), color, id, claim.getKey()) == 0) {
                            jdbc.update("INSERT INTO conquest_country_claims VALUES (?,?,?,?)", id, claim.getKey(), claim.getValue(), color);
                        }
                    }
                });
        session.setPersistenceVersion(next);
    }

    public ConquestGameSession load(String id) {
        var stored = db.load("conquest", id);
        var session = db.decode(stored.metadata(), ConquestGameSession.class);
        session.setPersistenceVersion(stored.version());
        session.setPlayers(db.jdbc.query("SELECT p.*,u.username AS current_username FROM conquest_players p "
                + "LEFT JOIN users u ON u.id=p.user_id WHERE p.session_id=? AND p.active=true ORDER BY p.player_order",
                (rs, row) -> new ConquestPlayer(rs.getString("player_id"),
                        rs.getString("current_username") == null
                                ? ("BOT".equals(rs.getString("player_type")) ? rs.getString("username") : null)
                                : rs.getString("current_username"),
                        rs.getString("color_hex"), ConquestPlayerType.valueOf(rs.getString("player_type")), rs.getInt("score"),
                        rs.getInt("conquered_count"), rs.getInt("remaining_lives"), false, rs.getBoolean("ready")), id));
        var rounds = db.jdbc.query("SELECT metadata FROM conquest_rounds WHERE session_id=? ORDER BY round_number DESC",
                (rs, row) -> db.decode(rs.getString(1), ConquestRound.class), id);
        if (!rounds.isEmpty()) session.setCurrentRound(rounds.get(0));
        session.setConqueredCountries(new ConcurrentHashMap<>());
        session.setConqueredCountryColors(new ConcurrentHashMap<>());
        db.jdbc.query("SELECT iso_code,player_id,color_hex FROM conquest_country_claims WHERE session_id=?", rs -> {
            session.getConqueredCountries().put(rs.getString("iso_code"), rs.getString("player_id"));
            String color = rs.getString("color_hex");
            if (color != null) session.getConqueredCountryColors().put(rs.getString("iso_code"), color);
        }, id);
        return session;
    }

    public String idByRoom(String room) { return db.idByRoom("conquest", room); }
    public boolean roomTaken(String room) { return db.roomTaken("conquest", room); }
    public void remove(String id) { db.remove("conquest", id); }
}
