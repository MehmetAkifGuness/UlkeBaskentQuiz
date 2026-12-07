package com.gunes.DunyaUlkeleri.security;

import java.util.Set;

public enum RoomRole {
    HOST(Set.of(RoomPermission.values())),
    PARTICIPANT(Set.of(RoomPermission.READ_STATE, RoomPermission.ANSWER, RoomPermission.READY, RoomPermission.LEAVE));

    private final Set<RoomPermission> permissions;
    RoomRole(Set<RoomPermission> permissions) { this.permissions = permissions; }
    public Set<RoomPermission> permissions() { return permissions; }
}
