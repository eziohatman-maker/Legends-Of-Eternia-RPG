package com.eternia.legends.client;

import com.eternia.legends.race.Race;

public final class RaceColors {
    public static int of(Race race) {
        if (race == null) return 0xFF8A8A9A;
        return switch (race) {
            case HUMANO -> 0xFFD9A441;
            case ELFO -> 0xFF58C46B;
            case ELFO_OSCURO -> 0xFF8E5BD0;
            case DEMONIO -> 0xFFD93A2B;
            case ANGEL -> 0xFFF4E7A1;
            case DRAGONOIDE -> 0xFFE0702A;
            case BESTIA -> 0xFFA8743E;
            case NO_MUERTO -> 0xFF7FB8A0;
            case ESPIRITU -> 0xFF6FD6F0;
            case ENANO -> 0xFFA9ADB8;
        };
    }

    private RaceColors() {}
}
