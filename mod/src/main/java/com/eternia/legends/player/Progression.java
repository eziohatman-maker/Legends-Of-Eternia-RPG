package com.eternia.legends.player;

/** Reglas numericas puras (sin clases de Minecraft) para poder probarlas aparte. */
public final class Progression {
    public static final int MAX_LEVEL = 100;
    public static final int POINTS_PER_LEVEL = 3;
    public static final int MAX_ATTRIBUTE = 100;

    public static int xpForNextLevel(int level) {
        return 50 + 25 * level + 5 * level * level;
    }

    public static int killXp(float maxHealth) {
        return Math.max(1, Math.min(500, Math.round(maxHealth / 2f)));
    }

    public static int maxMana(int level, int spirit) {
        return 100 + 2 * (level - 1) + 5 * spirit;
    }

    public static float manaPerSecond(int spirit) {
        return 1f + 0.05f * spirit;
    }

    private Progression() {}
}
