package com.gunes.DunyaUlkeleri.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameSessionTest {

    @Test
    void defaultsToThreeLivesWithoutOverwritingConfiguredLives() {
        GameSession standard = new GameSession();
        standard.onCreate();
        assertEquals(3, standard.getRemainingLives());

        GameSession oneLife = new GameSession();
        oneLife.setRemainingLives(1);
        oneLife.onCreate();
        assertEquals(1, oneLife.getRemainingLives());
    }
}
