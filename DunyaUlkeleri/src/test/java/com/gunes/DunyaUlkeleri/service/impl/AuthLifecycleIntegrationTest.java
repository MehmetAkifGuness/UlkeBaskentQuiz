package com.gunes.DunyaUlkeleri.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@SpringBootTest(properties = {
        "spring.mail.username=no-reply@example.test",
        "jwt.secret=acceptance-test-only-secret-at-least-64-characters-long-0123456789"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthLifecycleIntegrationTest {
    private static final String PASSWORD = "initial-test-password";
    private static final AtomicInteger CLIENT = new AtomicInteger();
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @MockBean JavaMailSender mail;
    private final LinkedBlockingQueue<MimeMessage> inbox = new LinkedBlockingQueue<>();
    private String username;
    private String email;
    private String clientIp;

    @BeforeEach
    void prepareIsolatedAccountAndMailTransport() {
        username = "accept-" + UUID.randomUUID().toString().substring(0, 8);
        email = username + "@example.test";
        clientIp = "192.0.2." + CLIENT.incrementAndGet();
        when(mail.createMimeMessage()).thenAnswer(call -> new MimeMessage((Session) null));
        doAnswer(call -> {
            MimeMessage message = call.getArgument(0);
            message.saveChanges();
            inbox.add(message);
            return null;
        }).when(mail).send(any(MimeMessage.class));
    }

    @AfterEach
    void removeOnlyTheFixtureAccount() {
        users.findByUsername(username).ifPresent(users::delete);
    }

    @Test
    void registerVerifyResetAndLogoutEnforceTheCompleteSessionLifecycle() throws Exception {
        register();
        assertFalse(account().isVerified());
        assertNotEquals(PASSWORD, account().getPassword());
        String verification = mailedCode();
        request(post("/api/auth/login"), credentials(PASSWORD), 403);
        verifyAccount(verification);
        assertTrue(account().isVerified());
        assertNull(account().getVerificationCode());
        request(post("/api/auth/verify"), Map.of("email", email, "code", verification), 400);
        String oldToken = login(PASSWORD);
        session(oldToken, 200);
        request(post("/api/auth/forgot-password"), Map.of("email", email), 200);
        String reset = mailedCode();
        request(post("/api/auth/reset-password"), resetRequest(reset, "replacement-password"), 200);
        assertNull(account().getResetCode());
        session(oldToken, 401);
        request(post("/api/auth/login"), credentials(PASSWORD), 401);
        request(post("/api/auth/reset-password"), resetRequest(reset, "another-password"), 400);
        String token = login("replacement-password");
        session(token, 200);
        mvc.perform(client(post("/api/auth/logout")).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        session(token, 401);
    }

    @Test
    void resendMailsThePersistedCodeAndVerifiedAccountsCannotResend() throws Exception {
        register();
        mailedCode();
        request(post("/api/auth/resend-verification").param("email", email), Map.of(), 200);
        String code = mailedCode();
        assertEquals(code, account().getVerificationCode());
        verifyAccount(code);
        request(post("/api/auth/resend-verification").param("email", email), Map.of(), 409);
        assertTrue(inbox.isEmpty());
    }

    @Test
    void expiredVerificationIsRejectedWithoutActivatingTheAccount() throws Exception {
        register();
        String code = mailedCode();
        User user = account();
        user.setCodeGenerationTime(LocalDateTime.now().minusMinutes(11));
        users.saveAndFlush(user);
        JsonNode response = request(post("/api/auth/verify"), Map.of("email", email, "code", code), 400);
        assertEquals("CODE_EXPIRED", response.path("code").asText());
        assertFalse(account().isVerified());
        request(post("/api/auth/login"), credentials(PASSWORD), 403);
    }

    @Test
    void wrongResetCodeDoesNotChangePasswordOrInvalidateTheCurrentSession() throws Exception {
        registerAndVerify();
        String token = login(PASSWORD);
        request(post("/api/auth/forgot-password"), Map.of("email", email), 200);
        String actualCode = mailedCode();
        String wrongCode = actualCode.equals("000000") ? "111111" : "000000";
        request(post("/api/auth/reset-password"), resetRequest(wrongCode, "replacement-password"), 400);
        assertEquals(1, account().getResetFailedAttemptCount());
        assertEquals(0, account().getFailedAttemptCount());
        session(token, 200);
        session(login(PASSWORD), 200);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"     ", "      ", "12345"})
    void invalidRegistrationPasswordIsRejectedBeforePersistence(String password) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", username);
        payload.put("email", email);
        payload.put("password", password);
        JsonNode response = request(post("/api/auth/register"), payload, 400);
        assertEquals("VALIDATION_ERROR", response.path("code").asText());
        assertTrue(users.findByUsername(username).isEmpty());
        verify(mail, never()).send(any(MimeMessage.class));
    }

    @Test
    void usernameAvatarAndAccountDeletionRespectTheNewSessionIdentity() throws Exception {
        registerAndVerify();
        String oldToken = login(PASSWORD);
        String renamed = username + "-new";
        JsonNode updated = request(put("/api/user/username").header("Authorization", "Bearer " + oldToken),
                Map.of("username", renamed), 200);
        assertEquals(renamed, updated.path("username").asText());
        username = renamed;
        String token = updated.path("token").asText();
        assertFalse(token.isBlank());
        session(oldToken, 401);
        session(token, 200);
        byte[] png = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAACAAAAAgCAIAAAD8GO2jAAAAKklEQVR4nO3NMQ0AAAgDsJnB/zt5qOAgadK/mfZUBAKBQCAQCAQCwZdgAT+TVFvIIXAyAAAAAElFTkSuQmCC");
        mvc.perform(client(multipart("/api/user/avatar/upload").file(
                        new MockMultipartFile("avatar", "avatar.png", "image/png", png)))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(client(get("/api/user/avatar/image/" + username)).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(content().bytes(png));
        mvc.perform(client(delete("/api/user/avatar/custom")).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        assertNull(account().getCustomAvatar());
        mvc.perform(client(delete("/api/user/account")).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        assertTrue(users.findByUsername(username).isEmpty());
        session(token, 401);
        request(post("/api/auth/login"), credentials(PASSWORD), 401);
    }

    private MockHttpServletRequestBuilder client(MockHttpServletRequestBuilder builder) {
        return builder.with(request -> { request.setRemoteAddr(clientIp); return request; });
    }

    private JsonNode request(MockHttpServletRequestBuilder builder, Object body, int expectedStatus) throws Exception {
        String response = mvc.perform(client(builder).contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsBytes(body)))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
        return json.readTree(response);
    }

    private void register() throws Exception {
        request(post("/api/auth/register"), Map.of("username", username, "email", email, "password", PASSWORD), 200);
    }

    private void registerAndVerify() throws Exception {
        register();
        verifyAccount(mailedCode());
    }

    private void verifyAccount(String code) throws Exception {
        request(post("/api/auth/verify"), Map.of("email", email, "code", code), 200);
    }

    private Map<String, String> credentials(String password) {
        return Map.of("username", username, "password", password);
    }

    private Map<String, String> resetRequest(String code, String password) {
        return Map.of("email", email, "resetCode", code, "newPassword", password);
    }

    private String login(String password) throws Exception {
        String token = request(post("/api/auth/login"), credentials(password), 200).path("token").asText();
        assertFalse(token.isBlank());
        return token;
    }

    private void session(String token, int expectedStatus) throws Exception {
        mvc.perform(client(get("/api/user/session")).header("Authorization", "Bearer " + token))
                .andExpect(status().is(expectedStatus));
    }

    private User account() {
        return users.findByUsername(username).orElseThrow();
    }

    private String mailedCode() throws Exception {
        MimeMessage message = inbox.poll(10, TimeUnit.SECONDS);
        assertNotNull(message, "Expected an email from the real template service");
        assertEquals(email, message.getAllRecipients()[0].toString());
        var matcher = Pattern.compile(">\\s*([0-9]{6})\\s*<").matcher(html(message));
        assertTrue(matcher.find(), "Mail must contain a six-digit code");
        return matcher.group(1);
    }

    private String html(Part part) throws Exception {
        if (part.isMimeType("text/html")) return part.getContent().toString();
        if (part.getContent() instanceof Multipart multipart) {
            for (int index = 0; index < multipart.getCount(); index++) {
                String content = html(multipart.getBodyPart(index));
                if (!content.isEmpty()) return content;
            }
        }
        return "";
    }
}
