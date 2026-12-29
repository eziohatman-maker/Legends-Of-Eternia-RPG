package com.eternia.legends.race;

import java.util.Locale;

/** Las dos ramas de evolucion (se elige una en el nivel 20). */
public enum Branch {
    PODER(Bonus.of(0, 2, 0, 0, 0.2, 0, 0)),
    SABIDURIA(Bonus.of(2, 0, 0, 1, 0, 40, 0.5));

    public final Bonus bonus;

    Branch(Bonus bonus) { this.bonus = bonus; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Branch byId(String id) {
        for (Branch b : values()) if (b.id().equals(id)) return b;
        return null;
    }
}
