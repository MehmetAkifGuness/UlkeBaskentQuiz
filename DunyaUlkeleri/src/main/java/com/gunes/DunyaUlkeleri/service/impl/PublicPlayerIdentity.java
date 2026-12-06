package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;

/** Public identity policy for all accounts. */
public final class PublicPlayerIdentity {
    private PublicPlayerIdentity() {}

    public static boolean isProtected(User user) {
        return user == null || user.isGuest() || !user.isVerified()
                || !user.isShowUsernameOnLeaderboard() || !user.isShowAvatarOnLeaderboard();
    }

    public static String name(User user, int position) {
        if (user != null && !user.isGuest() && user.isVerified()
                && user.isShowUsernameOnLeaderboard()
                && user.getUsername() != null && !user.getUsername().isBlank()) {
            return user.getUsername();
        }
        return "Kaşif " + Math.max(1, position);
    }

    public static int avatarId(User user) {
        return isProtected(user) || user.getAvatarId() == null ? 1 : user.getAvatarId();
    }

    public static boolean hasPublicCustomAvatar(User user) {
        return !isProtected(user)
                && user.getCustomAvatar() != null
                && user.getCustomAvatar().length > 0;
    }
}
