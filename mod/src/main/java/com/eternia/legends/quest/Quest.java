package com.eternia.legends.quest;

import java.util.Locale;

/** Cadena de misiones; se completan en orden. */
public enum Quest {
    CAZADOR(Type.KILL, 10, 100),
    APRENDIZ(Type.CAST, 15, 150),
    ACECHADORES(Type.STALKER, 5, 250),
    VETERANO(Type.KILL, 50, 400),
    MATADRAGONES(Type.DRAGONLING, 1, 600),
    ARCHIMAGO(Type.CAST, 100, 700),
    LEYENDA(Type.GOLEM, 1, 2000),
    ESTELAR(Type.CRYSTAL_CAST, 25, 1200),
    DESPERTAR(Type.AWAKEN, 1, 1600),
    HEREDERO(Type.WARDEN, 1, 2500);

    public enum Type { KILL, CAST, STALKER, DRAGONLING, GOLEM, CRYSTAL_CAST, AWAKEN, WARDEN }

    public final Type type;
    public final int goal;
    public final int xp;

    Quest(Type type, int goal, int xp) {
        this.type = type;
        this.goal = goal;
        this.xp = xp;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** null cuando ya se completaron todas. */
    public static Quest at(int index) {
        return index >= 0 && index < values().length ? values()[index] : null;
    }
}
