package com.eternia.legends.magic;

import java.util.Locale;

/** Lanzar un elemento y despues otro en pocos segundos potencia el segundo. */
public enum Combo {
    ELECTROCUCION(Element.AGUA, Element.RAYO, 2.0f),
    CONGELACION(Element.AGUA, Element.HIELO, 1.6f),
    TORMENTA_IGNEA(Element.FUEGO, Element.VIENTO, 1.8f),
    INCENDIO(Element.NATURALEZA, Element.FUEGO, 1.6f),
    FRACTURA(Element.HIELO, Element.TIERRA, 1.8f),
    ECLIPSE(Element.LUZ, Element.OSCURIDAD, 2.2f),
    AMANECER(Element.OSCURIDAD, Element.LUZ, 2.2f),
    PACTO(Element.ALMAS, Element.SANGRE, 1.8f),
    RESONANCIA(Element.CRYSTAL, Element.LUZ, 2.1f),
    FRACTURA_PRISMATICA(Element.HIELO, Element.CRYSTAL, 1.9f);

    public final Element first;
    public final Element second;
    public final float multiplier;

    Combo(Element first, Element second, float multiplier) {
        this.first = first;
        this.second = second;
        this.multiplier = multiplier;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static Combo of(Element previous, Element current) {
        for (Combo c : values()) if (c.first == previous && c.second == current) return c;
        return null;
    }
}
