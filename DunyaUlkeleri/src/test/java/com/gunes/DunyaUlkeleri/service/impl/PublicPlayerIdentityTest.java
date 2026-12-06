package com.gunes.DunyaUlkeleri.service.impl;

import com.gunes.DunyaUlkeleri.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PublicPlayerIdentityTest {
    @Test
    void playerIdentityUsesPositionBasedNameAndPresetAvatar() {
        User child = new User();
        child.setUsername("gercekAd");
        child.setAvatarId(4);
        child.setCustomAvatar(new byte[] {1});

        assertEquals("Kaşif 2", PublicPlayerIdentity.name(child, 2));
        assertEquals(1, PublicPlayerIdentity.avatarId(child));
        assertFalse(PublicPlayerIdentity.hasPublicCustomAvatar(child));
    }

    @Test
    void otherRegisteredPlayersAreAlsoPseudonymous() {
        User adult = new User();
        adult.setUsername("yetişkin");
        adult.setAvatarId(4);
        adult.setCustomAvatar(new byte[] {1});

        assertEquals("Kaşif 2", PublicPlayerIdentity.name(adult, 2));
        assertEquals(1, PublicPlayerIdentity.avatarId(adult));
        assertFalse(PublicPlayerIdentity.hasPublicCustomAvatar(adult));
    }

    @Test
    void legacyAndGuestAccountsRemainProtected() {
        User unknown = new User();
        unknown.setUsername("gizli");
        User guest = new User();
        guest.setGuest(true);

        assertEquals("Kaşif 1", PublicPlayerIdentity.name(unknown, 1));
        assertEquals("Kaşif 3", PublicPlayerIdentity.name(guest, 3));
    }

    @Test
    void optedInPlayerShowsUsernameWithoutPublishingPrivatePhoto() {
        User player = new User();
        player.setUsername("gorunenAd");
        player.setVerified(true);
        player.setCustomAvatar(new byte[] {1});
        player.setShowUsernameOnLeaderboard(true);

        assertEquals("gorunenAd", PublicPlayerIdentity.name(player, 2));
        assertFalse(PublicPlayerIdentity.hasPublicCustomAvatar(player));

        player.setGuest(true);
        assertEquals("Kaşif 2", PublicPlayerIdentity.name(player, 2));
    }
}
