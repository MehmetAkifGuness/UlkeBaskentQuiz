// Development prompts: docs/pdd/README.md.
// PDD-02
// PDD-06
package com.gunes.DunyaUlkeleri.repository.persistence;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import com.gunes.DunyaUlkeleri.service.LeagueService;

@Component
public class MultiplayerJdbcSupport {
    public final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final TransactionTemplate transaction;
    private final LeagueService league;

    public MultiplayerJdbcSupport(JdbcTemplate jdbc, ObjectMapper mapper, PlatformTransactionManager manager, LeagueService league) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.league = league;
        transaction = new TransactionTemplate(manager);
        // Publish to the mutable process cache only after the durable write commits.
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public String metadata(Object value, String... omitted) {
        ObjectNode node = mapper.valueToTree(value);
        node.remove(Arrays.asList(omitted));
        try { return mapper.writeValueAsString(node); }
        catch (JsonProcessingException error) { throw new IllegalStateException("Session cannot be encoded", error); }
    }

    public <T> T decode(String json, Class<T> type) {
        try { return mapper.readValue(json, type); }
        catch (JsonProcessingException error) { throw new IllegalStateException("Stored session cannot be decoded", error); }
    }

    public long save(String game, String id, String room, String status, String metadata,
                     long version, Consumer<JdbcTemplate> children) {
        String table = table(game);
        transaction.executeWithoutResult(tx -> {
            String activeRoom = "FINISHED".equals(status) || "CANCELLED".equals(status) ? null : normalize(room);
            if (version < 0) {
                jdbc.update("INSERT INTO " + table + " (session_id,room_code,status,metadata,version) VALUES (?,?,?,?,0)",
                        id, activeRoom, status, metadata);
            } else if (jdbc.update("UPDATE " + table + " SET room_code=?,status=?,metadata=?,version=version+1,updated_at=CURRENT_TIMESTAMP "
                    + "WHERE session_id=? AND version=? AND archived=false", activeRoom, status, metadata, id, version) != 1) {
                throw new OptimisticLockingFailureException("Session changed; reload before retrying");
            }
            children.accept(jdbc);
            if ("FINISHED".equals(status)) settle(game, id);
        });
        return version < 0 ? 0 : version + 1;
    }

    public StoredSession load(String game, String id) {
        var rows = jdbc.query("SELECT metadata,version FROM " + table(game) + " WHERE session_id=? AND archived=false",
                (rs, row) -> new StoredSession(rs.getString(1), rs.getLong(2)), required(id, "SESSION_ID_REQUIRED"));
        if (rows.isEmpty()) throw AppException.notFound("SESSION_NOT_FOUND", "Oyun oturumu bulunamadı.");
        return rows.get(0);
    }

    public String idByRoom(String game, String room) {
        var ids = jdbc.queryForList("SELECT session_id FROM " + table(game) + " WHERE room_code=? AND archived=false",
                String.class, normalize(required(room, "ROOM_CODE_REQUIRED")));
        if (ids.isEmpty()) throw AppException.notFound("ROOM_NOT_FOUND", "Oda bulunamadı.");
        return ids.get(0);
    }

    public boolean roomTaken(String game, String room) {
        return room != null && !room.isBlank() && jdbc.queryForObject("SELECT COUNT(*) FROM " + table(game)
                + " WHERE room_code=? AND archived=false", Integer.class, normalize(room)) > 0;
    }

    public void remove(String game, String id) {
        // Preserve rounds/participants for history while removing the public room.
        jdbc.update("UPDATE " + table(game) + " SET archived=true,room_code=null,"
                + "status=CASE WHEN status='FINISHED' THEN status ELSE 'CANCELLED' END WHERE session_id=?", id);
    }

    public Long userId(String username) {
        if (username == null) return null;
        List<Long> ids = jdbc.queryForList("SELECT id FROM users WHERE username=?", Long.class, username);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private void settle(String game, String id) {
        if (jdbc.update("UPDATE " + table(game) + " SET result_applied=true WHERE session_id=? AND result_applied=false", id) == 0) return;
        String points = "duel".equals(game) ? "score" : "conquered_count";
        var players = jdbc.query("SELECT u.username,p." + points + ",p.active FROM " + game
                + "_players p JOIN users u ON u.id=p.user_id WHERE p.session_id=? AND p.entered_match=true ORDER BY p.player_order",
                (rs, row) -> new ResultPlayer(rs.getString(1), rs.getInt(2), rs.getBoolean(3)), id);
        if (players.size() != 2) return;
        var first = players.get(0);
        var second = players.get(1);
        if (first.active() == second.active() && first.score() == second.score()) return;
        boolean firstWins = first.active() != second.active() ? first.active() : first.score() > second.score();
        league.applyMatchResult(firstWins ? first.username() : second.username(), firstWins ? second.username() : first.username());
    }

    private record ResultPlayer(String username, int score, boolean active) {}

    public static String required(String value, String code) {
        if (value == null || value.isBlank()) throw AppException.badRequest(code, "Oyun kimliği boş olamaz.");
        return value.trim();
    }

    private static String table(String game) {
        if (!"duel".equals(game) && !"conquest".equals(game)) throw new IllegalArgumentException("Unknown game");
        return game + "_sessions";
    }

    private static String normalize(String room) { return room == null ? null : room.trim().toUpperCase(Locale.ROOT); }
    public record StoredSession(String metadata, long version) {}
}
