import com.eternia.legends.magic.*;

public class MagicTest {
    public static void main(String[] args) {
        check(Element.values().length == 13, "13 elementos");
        check(Element.mastery(0) == 1 && Element.mastery(19) == 1 && Element.mastery(20) == 2 && Element.mastery(999) == 5, "maestria");
        check(Combo.of(Element.AGUA, Element.RAYO) == Combo.ELECTROCUCION, "combo");
        check(Combo.of(Element.RAYO, Element.AGUA) == null && Combo.of(null, Element.AGUA) == null, "sin combo");
        System.out.println("OK magia");
    }
    static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); }
}
