package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import com.gunes.DunyaUlkeleri.repository.UserRepository;
import com.gunes.DunyaUlkeleri.util.exception.AppException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SocialAccessService {
    private final UserRepository users;

    public void requireAllowed(String username) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> AppException.forbidden("SOCIAL_ACCESS_DISABLED", "Çevrim içi erişim kapalı."));
        if (user.isGuest() || !user.isVerified()) {
            throw AppException.forbidden("SOCIAL_ACCESS_DISABLED", "Çevrim içi erişim için doğrulanmış hesap gerekli.");
        }
    }
}
