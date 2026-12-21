package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
class UserCodeMigrationTest {
    @Test
    void freshSchemaSupportsIndependentResetState() {
        EmbeddedDatabase database = database(false);
        try {
            JdbcTemplate jdbc = new JdbcTemplate(database);
            jdbc.update("INSERT INTO users (username) VALUES ('new-user')");
            assertEquals(0, jdbc.queryForObject(
                    "SELECT reset_failed_attempt_count FROM users WHERE username='new-user'", Integer.class));
            assertNull(jdbc.queryForObject(
                    "SELECT reset_code_generation_time FROM users WHERE username='new-user'", Object.class));
        } finally {
            database.shutdown();
        }
    }

    @Test
    void upgradingKeepsTheAccountAndRequiresLegacyResetCodeReissue() {
        EmbeddedDatabase database = database(true);
        try {
            JdbcTemplate jdbc = new JdbcTemplate(database);
            assertEquals("legacy-user", jdbc.queryForObject("SELECT username FROM users", String.class));
            User user = new User();
            user.setResetCode(jdbc.queryForObject("SELECT reset_code FROM users", String.class));
            user.setResetCodeGenerationTime(jdbc.queryForObject(
                    "SELECT reset_code_generation_time FROM users", java.time.LocalDateTime.class));
            AppException error = assertThrows(AppException.class,
                    () -> new UserCodeServiceImpl().validateResetCode(user));
            assertEquals("CODE_EXPIRED", error.getCode());
        } finally {
            database.shutdown();
        }
    }

    private EmbeddedDatabase database(boolean legacy) {
        EmbeddedDatabaseBuilder builder = new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2).setName(UUID.randomUUID().toString())
                .addScript("db/migration/common/V1__users_bootstrap.sql");
        if (legacy) builder.addScript("fixtures/legacy-reset-code.sql");
        return builder.addScript("db/migration/common/V4__independent_password_reset_lifecycle.sql").build();
    }
}
