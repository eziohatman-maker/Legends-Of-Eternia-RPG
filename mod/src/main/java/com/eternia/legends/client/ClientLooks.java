package com.eternia.legends.client;

import com.eternia.legends.race.Race;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Que raza muestra cada jugador visible. No usa clases de cliente de Minecraft. */
public final class ClientLooks {
    public record Look(Race race, int stage, long castUntil) {}

    private static final Map<UUID, Look> LOOKS = new HashMap<>();

    public static void accept(UUID player, String race, int stage, boolean casting) {
        long until = casting ? System.currentTimeMillis() + 1500 : 0;
        LOOKS.put(player, new Look(Race.byId(race), stage, until));
    }

    public static Look get(UUID player) { return LOOKS.get(player); }

    public static void clear() { LOOKS.clear(); }

    private ClientLooks() {}
}
