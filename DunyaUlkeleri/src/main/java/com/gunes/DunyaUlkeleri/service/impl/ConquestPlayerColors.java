// Development prompts: docs/pdd/README.md.
// PDD-08
package com.gunes.DunyaUlkeleri.service.impl;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

final class ConquestPlayerColors {
    // Ardışık renkler karşıt oyuncu çifti olarak kullanılır.
    private static final List<String> PALETTE = List.of(
            "#FFE53935", "#FF42A5F5",
            "#FF43A047", "#FFAB47BC",
            "#FFFFB300", "#FF00838F",
            "#FFF4511E", "#FF5C6BC0"
    );

    private ConquestPlayerColors() {}

    static String randomFirst() {
        return PALETTE.get(ThreadLocalRandom.current().nextInt(PALETTE.size()));
    }

    static String opponentOf(String firstColor) {
        int index = PALETTE.indexOf(firstColor);
        if (index >= 0) return PALETTE.get(index ^ 1);

        String color;
        do {
            color = randomFirst();
        } while (color.equalsIgnoreCase(firstColor));
        return color;
    }

    static boolean isPaletteColor(String color) {
        return PALETTE.contains(color);
    }
}
