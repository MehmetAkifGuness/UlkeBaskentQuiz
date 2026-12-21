// Development prompts: docs/pdd/README.md.
// PDD-03
package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.dto.response.AuthResponse;
import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.security.JwtUtil;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GoogleAuthService {
    private final UserRepository users;
    private final GoogleTokenVerifier verifier;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse login(String idToken) {
        var identity = verifier.verify(idToken);
        User user = users.findByGoogleSubject(identity.subject()).orElse(null);
        if (user == null) {
            user = users.findByEmailIgnoreCase(identity.email()).orElse(null);
            if (user != null && user.getGoogleSubject() != null) {
                throw AppException.conflict("GOOGLE_ACCOUNT_CONFLICT",
                        "Bu e-posta başka bir Google hesabına bağlı.");
            }
            if (user == null) {
                user = new User();
                user.setUsername(nextUsername(identity.email()));
                user.setEmail(identity.email());
                user.setAvatarId(1);
            }
            user.setGoogleSubject(identity.subject());
        } else if (!identity.email().equalsIgnoreCase(user.getEmail())) {
            User emailOwner = users.findByEmailIgnoreCase(identity.email()).orElse(null);
            if (emailOwner != null && emailOwner.getId() != user.getId()) {
                throw AppException.conflict("GOOGLE_ACCOUNT_CONFLICT",
                        "Bu e-posta başka bir hesaba bağlı.");
            }
            user.setEmail(identity.email());
        }

        user.setVerified(true);
        user.setActiveTokenId(UUID.randomUUID().toString());
        users.save(user);

        AuthResponse response = new AuthResponse();
        response.setUsername(user.getUsername());
        response.setToken(jwtUtil.generateToken(user.getUsername(), user.getActiveTokenId()));
        response.setMessage("Google ile giriş başarılı.");
        return response;
    }

    private String nextUsername(String email) {
        String base = email.substring(0, email.indexOf('@'))
                .replaceAll("[^\\p{L}\\p{N}_]", "");
        if (base.length() < 3) base = "oyuncu";
        base = base.substring(0, Math.min(base.length(), 14));
        String candidate;
        do {
            candidate = base + "_" + UUID.randomUUID().toString().substring(0, 5);
        } while (users.existsByUsername(candidate));
        return candidate;
    }
}
