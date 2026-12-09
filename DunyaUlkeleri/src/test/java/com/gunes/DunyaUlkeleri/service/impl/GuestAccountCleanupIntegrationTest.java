package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.GameSession;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.GameSessionRepository;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("integration")
@SpringBootTest
@ActiveProfiles("test")
class GuestAccountCleanupIntegrationTest {
    @Autowired GuestAccountCleanupService cleanup;
    @Autowired UserRepository users;
    @Autowired GameSessionRepository sessions;
    @Autowired JdbcTemplate jdbc;

    @Test
    void removesOnlyExpiredGuestsAndTheirSessions() {
        User expiredGuest = createUser(true, 46);
        User recentGuest = createUser(true, 31);
        User oldAccount = createUser(false, 46);

        GameSession session = new GameSession();
        session.setUser(expiredGuest);
        session.setCategory("Europe");
        session.setGameMode("COUNTRY_TO_CAPITAL");
        session = sessions.saveAndFlush(session);

        cleanup.deleteExpiredGuests();

        assertFalse(users.existsById(expiredGuest.getId()));
        assertFalse(sessions.existsById(session.getId()));
        assertTrue(users.existsById(recentGuest.getId()));
        assertTrue(users.existsById(oldAccount.getId()));
    }

    private User createUser(boolean guest, int ageDays) {
        String id = UUID.randomUUID().toString();
        User user = new User();
        user.setUsername("cleanup-" + id);
        user.setEmail(id + "@example.test");
        user.setGuest(guest);
        user = users.saveAndFlush(user);
        jdbc.update("UPDATE users SET creation_date = ? WHERE id = ?",
                Timestamp.valueOf(LocalDateTime.now().minusDays(ageDays)), user.getId());
        return user;
    }
}
