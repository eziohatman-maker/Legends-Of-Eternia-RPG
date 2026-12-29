package com.eternia.legends.race;

public final class Evolution {
    public static final int EVOLVED_LEVEL = 15;
    public static final int BRANCH_LEVEL = 20;
    public static final int AWAKENING_LEVEL = 40;

    public static int stage(int level) {
        return level >= AWAKENING_LEVEL ? 3 : level >= EVOLVED_LEVEL ? 2 : 1;
    }

    public static Bonus total(Race race, Branch branch, Lineage lineage, int level) {
        if (race == null) return Bonus.NONE;
        double factor = 1 + 0.25 * (stage(level) - 1);
        Bonus b = race.bonus.scaled(factor);
        if (branch != null) b = b.plus(branch.bonus);
        if (lineage != null) b = b.plus(lineage.bonus);
        return b;
    }

    private Evolution() {}
}
