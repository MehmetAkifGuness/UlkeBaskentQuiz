package com.gunes.DunyaUlkeleri.service.impl;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import com.gunes.DunyaUlkeleri.service.UserCodeService;

/**
 * SRP: Handles verification/reset code generation + validation policies.
 *
 * <p>Persistence is intentionally left to the caller so that this class stays focused on
 * code lifecycle rules and can be reused in different use-cases.</p>
 */
@Service
public class UserCodeServiceImpl implements UserCodeService {

    private static final int MAX_ATTEMPTS = 5;
    private static final int EXPIRY_MINUTES = 10;
    private static final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String issueVerificationCode(User user) {
        final String code = generateCode();
        user.setVerificationCode(code);
        user.setCodeGenerationTime(LocalDateTime.now());
        user.setFailedAttemptCount(0);
        return code;
    }

    @Override
    public String issueResetCode(User user) {
        final String code = generateCode();
        user.setResetCode(code);
        user.setResetCodeGenerationTime(LocalDateTime.now());
        user.setResetFailedAttemptCount(0);
        return code;
    }

    @Override
    public void validateVerificationCode(User user) {
        requireUser(user);
        validateCode(user.getVerificationCode(), user.getCodeGenerationTime(), user.getFailedAttemptCount());
    }

    @Override
    public void validateResetCode(User user) {
        requireUser(user);
        validateCode(user.getResetCode(), user.getResetCodeGenerationTime(), user.getResetFailedAttemptCount());
    }

    private static void requireUser(User user) {
        if (user == null) {
            throw AppException.badRequest(
                    "USER_REQUIRED",
                    "Kullanıcı bilgisi zorunludur."
            );
        }
    }

    private static void validateCode(String code, LocalDateTime generatedAt, int failedAttempts) {
        if (code == null || code.isBlank() || generatedAt == null
                || !generatedAt.plusMinutes(EXPIRY_MINUTES).isAfter(LocalDateTime.now())) {
            throw AppException.badRequest(
                    "CODE_EXPIRED",
                    "Doğrulama kodunun süresi dolmuş (10 dakika). Lütfen yeni bir kod isteyin."
            );
        }

        if (failedAttempts >= MAX_ATTEMPTS) {
            throw AppException.tooManyRequests(
                    "TOO_MANY_ATTEMPTS",
                    "Çok fazla yanlış deneme yapıldı. Lütfen yeni bir kod isteyin."
            );
        }
    }

    @Override
    public void recordVerificationFailure(User user) {
        if (user == null) return;
        user.setFailedAttemptCount(user.getFailedAttemptCount() + 1);
    }

    @Override
    public void recordResetFailure(User user) {
        if (user == null) return;
        user.setResetFailedAttemptCount(user.getResetFailedAttemptCount() + 1);
    }

    @Override
    public void clearVerificationCode(User user) {
        if (user == null) return;
        user.setVerificationCode(null);
        user.setCodeGenerationTime(null);
        user.setFailedAttemptCount(0);
    }

    @Override
    public void clearResetCode(User user) {
        if (user == null) return;
        user.setResetCode(null);
        user.setResetCodeGenerationTime(null);
        user.setResetFailedAttemptCount(0);
    }

    private static String generateCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}
