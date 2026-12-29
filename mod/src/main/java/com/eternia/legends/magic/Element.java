package com.eternia.legends.magic;

import java.util.Locale;

/** Elementos, color, dano base y vida que cuesta usarlos. Sin clases de Minecraft. */
public enum Element {
    FUEGO(0xFF6A1F, 6, 0), AGUA(0x2F7BFF, 5, 0), HIELO(0xA8EFFF, 5, 0), RAYO(0xFFF04A, 7, 0),
    VIENTO(0xD8FFF0, 4, 0), TIERRA(0xB08A50, 7, 0), NATURALEZA(0x52D35A, 4, 0), LUZ(0xFFF6B0, 6, 0),
    OSCURIDAD(0x7A3FC0, 6, 0), SANGRE(0xC4102A, 8, 2), ALMAS(0x45E8D8, 6, 0),
    ESPACIO_TIEMPO(0xD060FF, 6, 0), PROHIBIDA(0x9A0050, 12, 4),
    CRYSTAL(0x65E4FF, 8, 0);

    public static final int[] MASTERY_XP = {0, 20, 60, 140, 300};
    public static final int[] MANA = {12, 30, 80};
    public static final int[] COOLDOWN_SECONDS = {1, 8, 60};
    public static final int[] REQUIRED_MASTERY = {1, 2, 4};
    public static final int FORBIDDEN_LEVEL = 30;

    public final int color;
    public final float damage;
    public final int healthCost;

    Element(int color, float damage, int healthCost) {
        this.color = color;
        this.damage = damage;
        this.healthCost = healthCost;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Element byId(String id) {
        for (Element e : values()) if (e.id().equals(id)) return e;
        return null;
    }

    /** Maestria 1..5 segun la experiencia acumulada. */
    public static int mastery(int xp) {
        int level = 1;
        for (int i = 1; i < MASTERY_XP.length; i++) if (xp >= MASTERY_XP[i]) level = i + 1;
        return level;
    }
}
