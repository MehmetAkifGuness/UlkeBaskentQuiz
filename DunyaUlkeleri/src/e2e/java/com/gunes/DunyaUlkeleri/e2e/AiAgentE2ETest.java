package com.gunes.DunyaUlkeleri.e2e;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.UserService;
import org.junit.jupiter.api.AfterEach;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.flyway.enabled=true", "spring.flyway.target=3",
        "spring.jpa.hibernate.ddl-auto=update", "app.multiplayer.persistence.enabled=true",
        "jwt.secret=agent-test-only-secret-at-least-32-characters"
})
@ActiveProfiles("test")
class AiAgentE2ETest {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        String url = System.getenv("CODEX_TEST_DB_URL");
        if (url == null || !url.matches("jdbc:postgresql://(localhost|127\\.0\\.0\\.1):[0-9]+/codex_[A-Za-z0-9_]+")) {
            throw new IllegalStateException("AI test requires an explicit localhost codex_* PostgreSQL database");
        }
        registry.add("spring.datasource.url", () -> url);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
        registry.add("spring.datasource.username", () -> System.getenv("CODEX_TEST_DB_USER"));
        registry.add("spring.datasource.password", () -> System.getenv("CODEX_TEST_DB_PASSWORD"));
    }

    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper mapper;
    @Autowired UserService userService;
    private String fixtureUsername;

    @AfterEach
    void removeFixture() {
        if (fixtureUsername != null && users.existsByUsername(fixtureUsername)) {
            userService.deleteAccount(fixtureUsername);
            assertFalse(users.existsByUsername(fixtureUsername));
        }
    }

    @Test
    void realModelGeneratesRunsAndAnalyzesScenariosAndRejectsBrokenBackend() throws Exception {
        String username = "agent-" + UUID.randomUUID();
        fixtureUsername = username;
        String password = UUID.randomUUID().toString();
        User user = new User();
        user.setUsername(username);
        user.setVerified(true);
        user.setPassword(encoder.encode(password));
        users.saveAndFlush(user);

        Path successDir = Path.of("target", "ai-agent-report");
        int code = runAgent("http://127.0.0.1:" + port, username, password, successDir);
        JsonNode success = mapper.readTree(successDir.resolve("report.json").toFile());
        assertEquals(0, code, "Real LLM stage failed; inspect target/ai-agent-report");
        assertTrue(success.path("passed").asBoolean());
        assertTrue(success.path("results").size() >= 3);
        assertEquals(success.path("results").size(), success.path("analysis").path("passedCount").asInt());
        assertEquals(0, success.path("analysis").path("failedCount").asInt());

        HttpServer broken = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        broken.createContext("/", exchange -> {
            byte[] body = "{\"message\":\"Intentional test fault\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(500, body.length);
            try (var stream = exchange.getResponseBody()) { stream.write(body); }
        });
        broken.start();
        try {
            Path failureDir = Path.of("target", "ai-agent-negative-report");
            int failureCode = runAgent("http://127.0.0.1:" + broken.getAddress().getPort(),
                    username, password, failureDir);
            JsonNode failure = mapper.readTree(failureDir.resolve("report.json").toFile());
            assertNotEquals(0, failureCode, "Broken backend must block deployment");
            assertFalse(failure.path("passed").asBoolean());
            assertTrue(failure.path("results").size() >= 3,
                    "Negative proof must execute assertions, not merely fail to contact the LLM");
            assertFalse(failure.has("error"), "Negative proof must complete the model analysis");
            for (JsonNode row : failure.path("results")) {
                assertTrue(row.has("passed"));
                assertFalse(row.path("passed").asBoolean(), "Broken backend must fail every scenario");
            }
            assertEquals(0, failure.path("analysis").path("passedCount").asInt(-1));
            assertEquals(failure.path("results").size(), failure.path("analysis").path("failedCount").asInt(-1));
        } finally {
            broken.stop(0);
        }
    }

    private int runAgent(String base, String username, String password, Path output) throws Exception {
        Files.createDirectories(output);
        String python = System.getenv().getOrDefault("PYTHON",
                System.getProperty("os.name").startsWith("Windows") ? "python" : "python3");
        Path script = Path.of("..", "tools", "ai-test-agent", "agent.py").toAbsolutePath().normalize();
        var builder = new ProcessBuilder(python, script.toString(), "--requirements",
                script.resolveSibling("requirements.txt").toString(), "--base-url", base,
                "--output", output.toAbsolutePath().toString());
        builder.environment().put("AGENT_TEST_USERNAME", username);
        builder.environment().put("AGENT_TEST_PASSWORD", password);
        builder.redirectErrorStream(true).redirectOutput(output.resolve("process.log").toFile());
        Process process = builder.start();
        try {
            assertTrue(process.waitFor(480, TimeUnit.SECONDS), "AI agent timed out");
            return process.exitValue();
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
