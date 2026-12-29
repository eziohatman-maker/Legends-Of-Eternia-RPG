import com.eternia.legends.player.Progression;

public class ProgressionTest {
    public static void main(String[] args) {
        check(Progression.xpForNextLevel(1) == 80, "xp nivel 1");
        check(Progression.killXp(20) == 10, "xp zombi");
        check(Progression.killXp(0.5f) == 1, "minimo");
        check(Progression.killXp(5000) == 500, "maximo");
        check(Progression.maxMana(1, 0) == 100, "mana inicial");
        long total = 0;
        for (int l = 1; l < Progression.MAX_LEVEL; l++) total += Progression.xpForNextLevel(l);
        System.out.println("OK. XP total hasta nivel 100: " + total);
    }
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
}
