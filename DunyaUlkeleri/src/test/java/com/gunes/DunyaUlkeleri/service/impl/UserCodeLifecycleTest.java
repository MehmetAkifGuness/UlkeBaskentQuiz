package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserCodeLifecycleTest {
    private final UserCodeServiceImpl codes = new UserCodeServiceImpl();

    @Test
    void issuingResetCodePreservesVerificationExpiryAndAttempts() {
        User user = verificationPending();
        LocalDateTime issuedAt = user.getCodeGenerationTime();

        codes.issueResetCode(user);

        assertEquals(issuedAt, user.getCodeGenerationTime());
        assertEquals(4, user.getFailedAttemptCount());
        assertEquals("123456", user.getVerificationCode());
    }

    @Test
    void clearingResetCodePreservesVerificationExpiryAndAttempts() {
        User user = verificationPending();
        user.setResetCode("654321");
        LocalDateTime issuedAt = user.getCodeGenerationTime();

        codes.clearResetCode(user);

        assertEquals(issuedAt, user.getCodeGenerationTime());
        assertEquals(4, user.getFailedAttemptCount());
        assertEquals("123456", user.getVerificationCode());
        assertNull(user.getResetCode());
    }

    @Test
    void verificationReissueCannotRefreshAnExpiredResetCode() {
        User user = new User();
        user.setResetCode("654321");
        user.setResetCodeGenerationTime(LocalDateTime.now().minusMinutes(11));
        user.setResetFailedAttemptCount(3);

        codes.issueVerificationCode(user);

        assertCodeError("CODE_EXPIRED", () -> codes.validateResetCode(user));
        assertEquals(3, user.getResetFailedAttemptCount());
        codes.validateVerificationCode(user);
    }

    @Test
    void verificationCleanupCannotUnlockABlockedResetCode() {
        User user = new User();
        codes.issueResetCode(user);
        user.setResetFailedAttemptCount(5);

        codes.clearVerificationCode(user);

        assertCodeError("TOO_MANY_ATTEMPTS", () -> codes.validateResetCode(user));
        assertNotNull(user.getResetCodeGenerationTime());
    }

    @Test
    void eachPurposeHasItsOwnFailedAttemptBudget() {
        User user = new User();
        codes.issueVerificationCode(user);
        codes.issueResetCode(user);

        for (int i = 0; i < 5; i++) codes.recordVerificationFailure(user);

        assertCodeError("TOO_MANY_ATTEMPTS", () -> codes.validateVerificationCode(user));
        codes.validateResetCode(user);
        for (int i = 0; i < 5; i++) codes.recordResetFailure(user);
        assertCodeError("TOO_MANY_ATTEMPTS", () -> codes.validateResetCode(user));
    }

    @Test
    void bothPurposesRejectCodesWithoutAnIssueTime() {
        User user = new User();
        user.setVerificationCode("123456");
        user.setResetCode("654321");

        assertCodeError("CODE_EXPIRED", () -> codes.validateVerificationCode(user));
        assertCodeError("CODE_EXPIRED", () -> codes.validateResetCode(user));
    }

    @Test
    void consumingEitherCodeLeavesTheOtherCodeUsable() {
        User user = new User();
        codes.issueVerificationCode(user);
        codes.issueResetCode(user);
        codes.clearResetCode(user);
        codes.validateVerificationCode(user);
        assertCodeError("CODE_EXPIRED", () -> codes.validateResetCode(user));

        codes.issueResetCode(user);
        codes.clearVerificationCode(user);
        codes.validateResetCode(user);
        assertCodeError("CODE_EXPIRED", () -> codes.validateVerificationCode(user));
    }

    @Test
    void resetIssueCannotRefreshAnExpiredVerificationCode() {
        User user = verificationPending();
        codes.issueResetCode(user);
        assertCodeError("CODE_EXPIRED", () -> codes.validateVerificationCode(user));
        codes.validateResetCode(user);
    }

    @Test
    void reissuingOneCodeResetsOnlyItsOwnFailures() {
        User user = new User();
        codes.issueVerificationCode(user);
        codes.issueResetCode(user);
        user.setFailedAttemptCount(5);
        user.setResetFailedAttemptCount(5);

        codes.issueVerificationCode(user);
        codes.validateVerificationCode(user);
        assertCodeError("TOO_MANY_ATTEMPTS", () -> codes.validateResetCode(user));

        codes.issueResetCode(user);
        codes.validateResetCode(user);
    }

    private void assertCodeError(String expected, Runnable action) {
        assertEquals(expected, assertThrows(AppException.class, action::run).getCode());
    }

    private User verificationPending() {
        User user = new User();
        user.setVerificationCode("123456");
        user.setCodeGenerationTime(LocalDateTime.now().minusMinutes(11));
        user.setFailedAttemptCount(4);
        return user;
    }
}
