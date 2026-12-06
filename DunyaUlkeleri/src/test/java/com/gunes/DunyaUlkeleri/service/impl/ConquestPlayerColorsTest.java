package com.gunes.DunyaUlkeleri.service.impl;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConquestPlayerColorsTest {

    @Test
    void pairedPlayersReceiveDifferentPaletteColors() {
        for (int i = 0; i < 100; i++) {
            String first = ConquestPlayerColors.randomFirst();
            String second = ConquestPlayerColors.opponentOf(first);

            assertTrue(ConquestPlayerColors.isPaletteColor(first));
            assertTrue(ConquestPlayerColors.isPaletteColor(second));
            assertNotEquals(first, second);
        }
    }
}
