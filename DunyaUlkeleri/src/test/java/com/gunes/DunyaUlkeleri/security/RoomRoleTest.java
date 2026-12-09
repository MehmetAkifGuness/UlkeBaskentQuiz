package com.gunes.DunyaUlkeleri.security;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class RoomRoleTest {
    @Test
    void hostHasEveryRoomPermission() {
        assertEquals(Set.of(RoomPermission.values()), RoomRole.HOST.permissions());
    }

    @Test
    void participantCanPlayButCannotControlOtherPlayersGame() {
        assertEquals(Set.of(RoomPermission.READ_STATE, RoomPermission.ANSWER,
                RoomPermission.READY, RoomPermission.LEAVE), RoomRole.PARTICIPANT.permissions());
        for (RoomPermission permission : Set.of(RoomPermission.START, RoomPermission.PAUSE, RoomPermission.RESUME)) {
            assertFalse(RoomRole.PARTICIPANT.permissions().contains(permission));
        }
    }

    @Test
    void callerCannotGrantItselfExtraPermissions() {
        assertThrows(UnsupportedOperationException.class,
                () -> RoomRole.PARTICIPANT.permissions().add(RoomPermission.START));
    }
}
