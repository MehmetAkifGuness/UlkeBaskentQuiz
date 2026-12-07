package com.gunes.DunyaUlkeleri.repository.persistence;

import java.util.ArrayList;

import org.springframework.stereotype.Repository;

import com.gunes.DunyaUlkeleri.entity.DuelGameSession;
import com.gunes.DunyaUlkeleri.entity.DuelPlayer;
import com.gunes.DunyaUlkeleri.entity.DuelRound;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class DuelSessionPersistence {
    private final MultiplayerJdbcSupport db;

    public DuelGameSession snapshot(DuelGameSession session) {
        var copy = db.decode(db.metadata(session, "finished"), DuelGameSession.class);
        copy.setPersistenceVersion(session.getPersistenceVersion());
        return copy;
    }

    public void save(DuelGameSession session) {
        String id = session.getSessionId();
        String metadata = db.metadata(session, "players", "currentRound");
        long next = db.save("duel", id, session.getRoomCode(), session.getStatus().name(), metadata,
                session.getPersistenceVersion(), jdbc -> {
                    jdbc.update("UPDATE duel_players SET active=false WHERE session_id=?", id);
                    for (int index = 0; index < session.getPlayers().size(); index++) {
                        DuelPlayer player = session.getPlayers().get(index);
                        String role = player.getPlayerId().equals(session.getHostPlayerId()) ? "HOST" : "PARTICIPANT";
                        boolean entered = session.getStatus() != com.gunes.DunyaUlkeleri.entity.DuelGameStatus.WAITING;
                        if (jdbc.update("UPDATE duel_players SET score=?,player_order=?,role_code=?,entered_match=(entered_match OR ?),active=true WHERE session_id=? AND player_id=?",
                                player.getScore(), index, role, entered, id, player.getPlayerId()) == 0) {
                            jdbc.update("INSERT INTO duel_players(session_id,player_id,user_id,username,score,player_order,role_code,entered_match) VALUES (?,?,?,?,?,?,?,?)",
                                    id, player.getPlayerId(), session.isVsBot() && player.getPlayerId().equals(session.getBotPlayerId())
                                            ? null : db.userId(player.getUsername()), player.getUsername(), player.getScore(), index, role, entered);
                        }
                    }
                    if (session.getCurrentRound() != null) saveRound(session.getCurrentRound(), id);
                });
        session.setPersistenceVersion(next);
    }

    private void saveRound(DuelRound round, String id) {
        var jdbc = db.jdbc;
        int number = round.getRoundNumber();
        String metadata = db.metadata(round, "options", "selectedByPlayerId", "timeTakenMsByPlayerId", "earnedScoreByPlayerId");
        if (jdbc.update("UPDATE duel_rounds SET metadata=? WHERE session_id=? AND round_number=?", metadata, id, number) == 0) {
            jdbc.update("INSERT INTO duel_rounds(session_id,round_number,metadata) VALUES (?,?,?)", id, number, metadata);
        }
        jdbc.update("DELETE FROM duel_round_options WHERE session_id=? AND round_number=?", id, number);
        if (round.getOptions() != null) {
            for (int index = 0; index < round.getOptions().size(); index++) {
                jdbc.update("INSERT INTO duel_round_options VALUES (?,?,?,?)", id, number, index, round.getOptions().get(index));
            }
        }
        for (var answer : round.getSelectedByPlayerId().entrySet()) {
            String playerId = answer.getKey();
            String selected = answer.getValue() == null ? "" : answer.getValue();
            long elapsed = round.getTimeTakenMsByPlayerId().getOrDefault(playerId, 0L);
            int earned = round.getEarnedScoreByPlayerId().getOrDefault(playerId, 0);
            if (jdbc.update("UPDATE duel_answers SET selected_option=?,time_taken_ms=?,earned_score=? "
                    + "WHERE session_id=? AND round_number=? AND player_id=?", selected, elapsed, earned, id, number, playerId) == 0) {
                jdbc.update("INSERT INTO duel_answers VALUES (?,?,?,?,?,?)", id, number, playerId, selected, elapsed, earned);
            }
        }
    }

    public DuelGameSession load(String id) {
        var stored = db.load("duel", id);
        var session = db.decode(stored.metadata(), DuelGameSession.class);
        session.setPersistenceVersion(stored.version());
        session.setPlayers(db.jdbc.query("SELECT p.*,u.username AS current_username FROM duel_players p "
                + "LEFT JOIN users u ON u.id=p.user_id WHERE p.session_id=? AND p.active=true ORDER BY p.player_order",
                (rs, row) -> new DuelPlayer(rs.getString("player_id"),
                        rs.getString("current_username") == null
                                ? (session.isVsBot() && rs.getString("player_id").equals(session.getBotPlayerId()) ? rs.getString("username") : null)
                                : rs.getString("current_username"),
                        rs.getInt("score"), false), id));
        var rounds = db.jdbc.query("SELECT round_number,metadata FROM duel_rounds WHERE session_id=? ORDER BY round_number DESC",
                (rs, row) -> db.decode(rs.getString("metadata"), DuelRound.class), id);
        if (!rounds.isEmpty()) {
            DuelRound round = rounds.get(0);
            round.setOptions(new ArrayList<>(db.jdbc.queryForList("SELECT option_text FROM duel_round_options "
                    + "WHERE session_id=? AND round_number=? ORDER BY option_index", String.class, id, round.getRoundNumber())));
            db.jdbc.query("SELECT player_id,selected_option,time_taken_ms,earned_score FROM duel_answers WHERE session_id=? AND round_number=?",
                    rs -> {
                        String pid = rs.getString("player_id");
                        round.getSelectedByPlayerId().put(pid, rs.getString("selected_option"));
                        round.getTimeTakenMsByPlayerId().put(pid, rs.getLong("time_taken_ms"));
                        round.getEarnedScoreByPlayerId().put(pid, rs.getInt("earned_score"));
                    }, id, round.getRoundNumber());
            session.setCurrentRound(round);
        }
        return session;
    }

    public String idByRoom(String room) { return db.idByRoom("duel", room); }
    public boolean roomTaken(String room) { return db.roomTaken("duel", room); }
    public void remove(String id) { db.remove("duel", id); }
}
