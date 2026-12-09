package com.gunes.DunyaUlkeleri;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@Tag("integration")
@SpringBootTest(properties = {
        "spring.flyway.enabled=true",
        // PostgreSQL question seed uses ON CONFLICT; validated against PostgreSQL separately.
        "spring.flyway.target=1",
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.datasource.url=jdbc:h2:mem:schema_bootstrap;MODE=PostgreSQL;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles("test")
class SchemaBootstrapIntegrationTest {
    @Autowired JdbcTemplate jdbc;

    @Test
    void bootstrapKeepsSixApplicationTablesWithoutRoleInfrastructure() {
        assertEquals(6, jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = 'PUBLIC' AND table_name IN ('USERS','QUESTION','GAME_SESSION',"
                + "'SESSION_ASKED_QUESTIONS','USER_CATEGORY_SCORES','USER_MISTAKES')", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema = 'PUBLIC' AND table_name IN "
                + "('ROLES','PERMISSIONS','USER_ROLES','ROLE_PERMISSIONS')", Integer.class));
    }
}
