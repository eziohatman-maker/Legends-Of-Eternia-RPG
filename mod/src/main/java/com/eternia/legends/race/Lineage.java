package com.eternia.legends.race;

import java.util.Locale;

public enum Lineage {
    LUNAR(Bonus.of(0, 0, 0.03, 0, 0, 30, 0.3), 0),          // heredado: 10% al elegir raza
    ANTIGUO(Bonus.of(4, 1, 0, 1, 0, 20, 0), 30),            // desbloqueado: nivel 30
    SEGADOR(Bonus.of(0, 2, 0, 0, 0.1, 0, 0), 50),           // 50 no muertos
    LLAMA(Bonus.of(2, 1.5, 0, 0, 0, 20, 0), 20),            // 20 blazes
    VACIO(Bonus.of(0, 0, 0.08, 0, 0, 40, 0.3), 30),         // 30 endermen
    DRACONICO(Bonus.of(8, 2, 0, 3, 0, 30, 0.3), 1);         // Dragon del End

    public final Bonus bonus;
    /** Nivel o numero de victorias necesario. */
    public final int goal;

    Lineage(Bonus bonus, int goal) {
        this.bonus = bonus;
        this.goal = goal;
    }

    /** Sorteo con un numero 0..99; null = sin linaje. */
    public static Lineage random(int roll) {
        if (roll < 40) return null;
        if (roll < 60) return LUNAR;
        if (roll < 72) return LLAMA;
        if (roll < 84) return SEGADOR;
        if (roll < 92) return ANTIGUO;
        if (roll < 98) return VACIO;
        return DRACONICO;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Lineage byId(String id) {
        for (Lineage l : values()) if (l.id().equals(id)) return l;
        return null;
    }
}
