package com.gunes.DunyaUlkeleri.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;

@Tag("integration")
@SpringBootTest(properties = {
    "spring.flyway.enabled=true", "spring.flyway.target=3",
    "spring.jpa.hibernate.ddl-auto=update", "app.multiplayer.persistence.enabled=true",
    "spring.datasource.url=jdbc:h2:mem:multiplayer_application;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "jwt.secret=12345678901234567890123456789012"
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
class MultiplayerApplicationIntegrationTest {
    @DynamicPropertySource
    static void optionalPostgres(DynamicPropertyRegistry registry) {
        String url = System.getenv("CODEX_TEST_DB_URL");
        if (url != null && !url.isBlank()) {
            registry.add("spring.datasource.url", () -> url);
            registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
            registry.add("spring.datasource.username", () -> System.getenv("CODEX_TEST_DB_USER"));
            registry.add("spring.datasource.password", () -> System.getenv("CODEX_TEST_DB_PASSWORD"));
        }
    }
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired JwtUtil jwt;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired com.gunes.DunyaUlkeleri.repository.DuelSessionStore duels;
    @Autowired com.gunes.DunyaUlkeleri.repository.persistence.DuelSessionPersistence duelPersistence;
    @Autowired com.gunes.DunyaUlkeleri.repository.ConquestSessionStore conquests;
    @Autowired StompSessionAuthInterceptor stomp;

    @Test
    void fifteenApplicationTablesAndRestRoomOwnershipAreEnforced() throws Exception {
        assertEquals(15, jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.tables "
                + "WHERE table_schema IN ('PUBLIC','public') AND table_name NOT IN ('flyway_schema_history','FLYWAY_SCHEMA_HISTORY')", Integer.class));
        String owner = token();
        String outsider = token();
        String json = mvc.perform(post("/api/conquest/sessions").header("Authorization", owner)
                .contentType(MediaType.APPLICATION_JSON).content("{\"continentFilter\":\"ALL\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var response = mapper.readTree(json);
        String id = response.path("sessionId").asText();
        String pid = response.path("playerId").asText();
        mvc.perform(get("/api/conquest/sessions/{id}", id).header("Authorization", outsider))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/conquest/sessions/{id}/leave", id).header("Authorization", outsider)
                .contentType(MediaType.APPLICATION_JSON).content("{\"playerId\":\"" + pid + "\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/conquest/sessions/{id}", id).header("Authorization", owner))
                .andExpect(status().isOk());
        mvc.perform(get("/api/user/multiplayer-history").header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].sessionId").value(id));
        mvc.perform(get("/api/user/multiplayer-history").header("Authorization", outsider))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/conquest/sessions/{id}/access", id).header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("HOST"));
        String joinedJson = mvc.perform(post("/api/conquest/sessions/{code}/join", response.path("roomCode").asText())
                .header("Authorization", outsider).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String joinedId = mapper.readTree(joinedJson).path("playerId").asText();
        mvc.perform(get("/api/conquest/sessions/{id}/access", id).header("Authorization", outsider))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("PARTICIPANT"));
        mvc.perform(post("/api/conquest/sessions/{id}/pause", id).header("Authorization", outsider)
                .contentType(MediaType.APPLICATION_JSON).content("{\"playerId\":\"" + joinedId + "\"}"))
                .andExpect(status().isForbidden());
        var attributes = new java.util.HashMap<String, Object>();
        attributes.put("activeJwt", outsider.substring(7));
        var start = org.springframework.messaging.simp.stomp.StompHeaderAccessor.create(
                org.springframework.messaging.simp.stomp.StompCommand.SEND);
        start.setSessionAttributes(attributes); start.setDestination("/app/conquest.start");
        var message = org.springframework.messaging.support.MessageBuilder.createMessage(
                ("{\"sessionId\":\"" + id + "\",\"playerId\":\"" + joinedId + "\"}")
                        .getBytes(java.nio.charset.StandardCharsets.UTF_8), start.getMessageHeaders());
        assertThrows(org.springframework.security.access.AccessDeniedException.class,
                () -> stomp.preSend(message, org.mockito.Mockito.mock(org.springframework.messaging.MessageChannel.class)));
        var live = conquests.requireById(id);
        live.setStatus(com.gunes.DunyaUlkeleri.entity.ConquestGameStatus.STARTED);
        conquests.save(live);
        mvc.perform(post("/api/conquest/sessions/{id}/pause", id).header("Authorization", owner)
                .contentType(MediaType.APPLICATION_JSON).content("{\"playerId\":\"" + pid + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAUSED"));
        mvc.perform(post("/api/conquest/sessions/{id}/resume", id).header("Authorization", outsider)
                .contentType(MediaType.APPLICATION_JSON).content("{\"playerId\":\"" + joinedId + "\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/conquest/sessions/{id}/resume", id).header("Authorization", owner)
                .contentType(MediaType.APPLICATION_JSON).content("{\"playerId\":\"" + pid + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("STARTED"));
    }

    private String token() {
        User user = new User();
        user.setUsername("game-" + UUID.randomUUID());
        user.setVerified(true);
        user.setActiveTokenId(UUID.randomUUID().toString());
        users.saveAndFlush(user);
        return "Bearer " + jwt.generateToken(user.getUsername(), user.getActiveTokenId());
    }

    @Test
    void logoutRevokesTheJwtOnTheServer() throws Exception {
        String token = token();
        mvc.perform(post("/api/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());
        mvc.perform(get("/api/user/session").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    void durableFinishUpdatesJpaTrophiesOnceAndAccountDeletionPreservesTheMatch() {
        String a = "winner-" + UUID.randomUUID();
        String b = "loser-" + UUID.randomUUID();
        User first = new User(); first.setUsername(a); first.setVerified(true);
        User second = new User(); second.setUsername(b); second.setVerified(true);
        first = users.saveAndFlush(first); second = users.saveAndFlush(second);
        var match = new com.gunes.DunyaUlkeleri.entity.DuelGameSession();
        match.setSessionId(UUID.randomUUID().toString());
        match.setRoomCode(UUID.randomUUID().toString().substring(0, 8));
        match.setStatus(com.gunes.DunyaUlkeleri.entity.DuelGameStatus.FINISHED);
        match.addPlayer(new com.gunes.DunyaUlkeleri.entity.DuelPlayer("a", a, 100, true));
        match.addPlayer(new com.gunes.DunyaUlkeleri.entity.DuelPlayer("b", b, 0, true));
        duels.save(match);
        int gained = users.findById(first.getId()).orElseThrow().getTrophies();
        assertTrue(gained > 0);
        duels.save(match);
        assertEquals(gained, users.findById(first.getId()).orElseThrow().getTrophies());
        users.deleteById(first.getId()); users.flush();
        var restored = duelPersistence.load(match.getSessionId());
        assertNull(restored.getPlayer("a").getUsername());
        assertEquals(100, restored.getPlayer("a").getScore());
        assertEquals(b, restored.getPlayer("b").getUsername());
    }
}
