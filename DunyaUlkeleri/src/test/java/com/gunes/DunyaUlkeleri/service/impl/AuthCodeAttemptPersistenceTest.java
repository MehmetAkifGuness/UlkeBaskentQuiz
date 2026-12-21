package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.dto.request.NewPasswordRequest;
import com.gunes.DunyaUlkeleri.dto.request.VerifyCodeRequest;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.service.AuthService;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("integration")
@SpringBootTest
@ActiveProfiles("test")
class AuthCodeAttemptPersistenceTest {
    @Autowired AuthService authService;
    @Autowired UserRepository userRepository;

    @Test
    void verificationFailuresPersistAndEventuallyBlockFurtherGuesses() {
        User user = createUser();
        user.setVerificationCode("123456");
        userRepository.saveAndFlush(user);

        VerifyCodeRequest request = new VerifyCodeRequest();
        request.setEmail(user.getEmail());
        request.setCode("000000");

        for (int attempt = 1; attempt <= 5; attempt++) {
            AppException error = assertThrows(AppException.class,
                    () -> authService.verifyEmail(request));
            assertEquals("INVALID_VERIFICATION_CODE", error.getCode());
            assertEquals(attempt, reload(user).getFailedAttemptCount());
        }
        AppException blocked = assertThrows(AppException.class,
                () -> authService.verifyEmail(request));
        assertEquals("TOO_MANY_ATTEMPTS", blocked.getCode());
    }

    @Test
    void passwordResetFailuresPersist() {
        User user = createUser();
        user.setResetCode("654321");
        user.setResetCodeGenerationTime(LocalDateTime.now());
        userRepository.saveAndFlush(user);

        NewPasswordRequest request = new NewPasswordRequest();
        request.setEmail(user.getEmail());
        request.setResetCode("000000");
        request.setNewPassword("new-password");

        AppException error = assertThrows(AppException.class,
                () -> authService.resetPassword(request));
        assertEquals("INVALID_RESET_CODE", error.getCode());
        assertEquals(1, reload(user).getResetFailedAttemptCount());
        assertEquals(0, reload(user).getFailedAttemptCount());
    }

    private User createUser() {
        String id = UUID.randomUUID().toString();
        User user = new User();
        user.setUsername("code-test-" + id);
        user.setEmail(id + "@example.test");
        user.setCodeGenerationTime(LocalDateTime.now());
        return user;
    }

    private User reload(User user) {
        return userRepository.findByEmail(user.getEmail()).orElseThrow();
    }
}
