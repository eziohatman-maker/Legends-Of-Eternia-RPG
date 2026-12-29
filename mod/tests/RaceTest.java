import com.eternia.legends.race.*;

public class RaceTest {
    public static void main(String[] args) {
        check(Race.values().length == 10, "10 razas");
        check(Evolution.stage(14) == 1 && Evolution.stage(15) == 2 && Evolution.stage(40) == 3, "etapas");
        check(Evolution.total(null, null, null, 50) == Bonus.NONE, "sin raza");
        check(Evolution.total(Race.ELFO, null, null, 40).health() == -2, "la debilidad no crece");
        check(Evolution.total(Race.DEMONIO, null, null, 40).damage() == 3, "la ventaja crece");
        check(Race.byId("enano") == Race.ENANO && Race.byId("") == null, "ids");
        for (Race r : Race.values()) {
            double health = 20 + Evolution.total(r, null, null, 1).health();
            check(health >= 14, "vida minima " + r);
            check(r.manaCost <= 60, "coste usable " + r);
        }
        System.out.println("OK razas");
    }
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
}
