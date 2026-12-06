package com.gunes.DunyaUlkeleri.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LegacyClientSupport {
    private final Instant cutoff;

    public LegacyClientSupport(@Value("${LEGACY_CLIENT_SUPPORT_UNTIL:}") String cutoff) {
        this.cutoff = cutoff == null || cutoff.isBlank() ? Instant.EPOCH : Instant.parse(cutoff);
    }

    public boolean isActive() {
        return Instant.now().isBefore(cutoff);
    }
}
