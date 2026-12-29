package com.eternia.legends.player;

import java.util.Locale;

public enum Stat {
    FUERZA, AGILIDAD, VITALIDAD, ESPIRITU;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
