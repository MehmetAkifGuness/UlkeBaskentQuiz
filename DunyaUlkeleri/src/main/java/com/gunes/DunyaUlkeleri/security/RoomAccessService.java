// Development prompts: docs/pdd/README.md.
// PDD-06
package com.gunes.DunyaUlkeleri.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.gunes.DunyaUlkeleri.repository.ConquestSessionStore;
import com.gunes.DunyaUlkeleri.repository.DuelSessionStore;
import com.gunes.DunyaUlkeleri.util.exception.AppException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoomAccessService {
    private final DuelSessionStore duels;
    private final ConquestSessionStore conquests;
    private final JdbcTemplate jdbc;
    @Value("${app.multiplayer.persistence.enabled:true}")
    private boolean persistent;

    public void require(String game, String id, String playerId, String username) {
        if (!"duel".equals(game) && !"conquest".equals(game)) throw new IllegalArgumentException("Unknown game");
        boolean allowed;
        if (persistent) {
            String sql = "SELECT COUNT(*) FROM " + game + "_players p JOIN users u ON u.id=p.user_id "
                    + "JOIN " + game + "_sessions s ON s.session_id=p.session_id "
                    + "WHERE p.session_id=? AND p.active=true AND s.archived=false AND u.username=?";
            allowed = (playerId == null
                    ? jdbc.queryForObject(sql, Integer.class, id, username)
                    : jdbc.queryForObject(sql + " AND p.player_id=?", Integer.class, id, username, playerId)) > 0;
        } else if ("duel".equals(game)) {
            var session = duels.requireById(id);
            allowed = session.getPlayers().stream().anyMatch(p -> username.equals(p.getUsername())
                    && (playerId == null || playerId.equals(p.getPlayerId())));
        } else {
            var session = conquests.requireById(id);
            allowed = session.getPlayers().stream().anyMatch(p -> username.equals(p.getUsername())
                    && (playerId == null || playerId.equals(p.getPlayerId())));
        }
        if (!allowed) throw AppException.forbidden("ROOM_ACCESS_DENIED", "Bu oda veya oyuncu için erişim izniniz yok.");
    }

    public void requirePlayer(String game, String id, String playerId, String username) {
        if (playerId == null || playerId.isBlank()) throw AppException.badRequest("PLAYER_ID_REQUIRED", "Oyuncu kimliği gerekli.");
        require(game, id, playerId, username);
    }

    public Access access(String game, String id, String username) {
        require(game, id, null, username);
        RoomRole role;
        if (persistent) {
            role = RoomRole.valueOf(jdbc.queryForObject("SELECT p.role_code FROM " + game
                    + "_players p JOIN users u ON u.id=p.user_id WHERE p.session_id=? AND p.active=true AND u.username=?",
                    String.class, id, username));
        } else if ("duel".equals(game)) {
            var session = duels.requireById(id);
            var host = session.getPlayer(session.getHostPlayerId());
            role = host != null && username.equals(host.getUsername()) ? RoomRole.HOST : RoomRole.PARTICIPANT;
        } else {
            var session = conquests.requireById(id);
            var host = session.getPlayer(session.getHostPlayerId());
            role = host != null && username.equals(host.getUsername()) ? RoomRole.HOST : RoomRole.PARTICIPANT;
        }
        return new Access(role, role.permissions());
    }

    public void requirePermission(String game, String id, String playerId, String username, RoomPermission permission) {
        requirePlayer(game, id, playerId, username);
        if (!access(game, id, username).permissions().contains(permission)) {
            throw AppException.forbidden("ROOM_PERMISSION_DENIED", "Bu işlem için oda sahibi olmalısınız.");
        }
    }

    public record Access(RoomRole role, java.util.Set<RoomPermission> permissions) {}
}
