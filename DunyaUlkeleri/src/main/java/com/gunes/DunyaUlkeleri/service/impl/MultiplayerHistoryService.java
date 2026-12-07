package com.gunes.DunyaUlkeleri.service.impl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.multiplayer.persistence.enabled", havingValue = "true", matchIfMissing = true)
public class MultiplayerHistoryService {
    private final JdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public List<MatchSummary> list(String username) {
        var matches = new ArrayList<MatchSummary>();
        for (String game : List.of("duel", "conquest")) {
            matches.addAll(jdbc.query("SELECT s.session_id,s.status,s.updated_at,s.archived,p.player_id,p.score,p.active "
                    + "FROM " + game + "_sessions s JOIN " + game + "_players p ON p.session_id=s.session_id "
                    + "JOIN users u ON u.id=p.user_id WHERE u.username=? ORDER BY s.updated_at DESC LIMIT 100",
                    (rs, row) -> {
                        boolean canResume = rs.getBoolean("active") && !rs.getBoolean("archived")
                                && !List.of("FINISHED", "CANCELLED").contains(rs.getString("status"));
                        return new MatchSummary(rs.getString("session_id"), game, rs.getString("status"),
                                rs.getString("player_id"), rs.getInt("score"), rs.getTimestamp("updated_at").toInstant(), canResume);
                    }, username));
        }
        return matches.stream().sorted(Comparator.comparing(MatchSummary::updatedAt).reversed()).limit(100).toList();
    }

    public record MatchSummary(String sessionId, String game, String status, String playerId,
                               int score, Instant updatedAt, boolean canResume) {}
}
