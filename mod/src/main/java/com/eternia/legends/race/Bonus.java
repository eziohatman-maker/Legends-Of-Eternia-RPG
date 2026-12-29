package com.eternia.legends.race;

/** Modificadores de una raza, rama o linaje. speed y attackSpeed: 0.10 = +10% / +0.10. */
public record Bonus(double health, double damage, double speed, double armor,
                    double attackSpeed, int mana, float regen) {
    public static final Bonus NONE = new Bonus(0, 0, 0, 0, 0, 0, 0);

    public static Bonus of(double health, double damage, double speed, double armor,
                           double attackSpeed, int mana, double regen) {
        return new Bonus(health, damage, speed, armor, attackSpeed, mana, (float) regen);
    }

    public Bonus plus(Bonus o) {
        return new Bonus(health + o.health, damage + o.damage, speed + o.speed, armor + o.armor,
                attackSpeed + o.attackSpeed, mana + o.mana, regen + o.regen);
    }

    /** La evolucion potencia las ventajas; las desventajas no crecen. */
    public Bonus scaled(double f) {
        return new Bonus(up(health, f), up(damage, f), up(speed, f), up(armor, f),
                up(attackSpeed, f), (int) up(mana, f), (float) up(regen, f));
    }

    private static double up(double v, double f) { return v > 0 ? v * f : v; }
}
