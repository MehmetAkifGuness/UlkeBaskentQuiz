package com.gunes.DunyaUlkeleri.service;

import com.gunes.DunyaUlkeleri.dto.response.UserProfileResponse;
import com.gunes.DunyaUlkeleri.dto.response.AuthResponse;

public interface UserService {
    
    // updateWinStreak metodunu tamamen sildik, sadece profil getirme kaldı.
    // Parametre olarak artık 'email' değil 'username' alıyor.
    UserProfileResponse getUserProfile(String username);
    UserProfileResponse updateLeaderboardNameVisibility(String username, boolean visible);
    UserProfileResponse updateLeaderboardAvatarVisibility(String username, boolean visible);
    void updateAvatar(String username, Integer avatarId);

    AuthResponse updateUsername(String username, String newUsername);

    UserProfileResponse uploadCustomAvatar(String username, byte[] imageBytes, String contentType);

    void clearCustomAvatar(String username);

    void deleteAccount(String username);
}
