package com.gunes.DunyaUlkeleri.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@lombok.NoArgsConstructor
public class DuelPlayer {
    private String playerId;
    private String username;
    private int score;
    private boolean connected;
}

