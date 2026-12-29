package com.eternia.legends.race;

import java.util.Locale;

/** vida(puntos, 2 = 1 corazon), dano, velocidad, armadura, vel. ataque, mana, regen; coste y espera de la habilidad. */
public enum Race {
    HUMANO(Bonus.of(2, 0.5, 0.02, 0, 0.1, 10, 0.1), 30, 45),
    ELFO(Bonus.of(-2, 0, 0.08, 0, 0.1, 40, 0.5), 35, 30),
    ELFO_OSCURO(Bonus.of(-2, 1, 0.05, 0, 0, 35, 0.3), 40, 40),
    DEMONIO(Bonus.of(2, 2, 0, 0, 0, 10, 0), 45, 60),
    ANGEL(Bonus.of(-4, 0, 0.05, 0, 0, 40, 0.5), 40, 30),
    DRAGONOIDE(Bonus.of(4, 1, -0.08, 4, 0, 0, 0), 40, 25),
    BESTIA(Bonus.of(2, 1, 0.12, 0, 0.3, -40, 0), 25, 30),
    NO_MUERTO(Bonus.of(4, 0.5, -0.05, 2, 0, 0, 0), 35, 25),
    ESPIRITU(Bonus.of(-6, -1, 0.05, 0, 0, 80, 1.0), 30, 12),
    ENANO(Bonus.of(6, 0.5, -0.10, 3, -0.1, -20, 0), 35, 60);

    public final Bonus bonus;
    public final int manaCost;
    public final int cooldownSeconds;

    Race(Bonus bonus, int manaCost, int cooldownSeconds) {
        this.bonus = bonus;
        this.manaCost = manaCost;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** null si no existe. */
    public static Race byId(String id) {
        for (Race r : values()) if (r.id().equals(id)) return r;
        return null;
    }
}
