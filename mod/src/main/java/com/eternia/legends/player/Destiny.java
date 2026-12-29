package com.eternia.legends.player;

import com.eternia.legends.magic.Element;
import com.eternia.legends.race.Lineage;
import com.eternia.legends.race.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Reparte raza y linaje al azar. */
public final class Destiny {
    public static void roll(ServerPlayer player) {
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            Race race = Race.values()[player.getRandom().nextInt(Race.values().length)];
            Lineage lineage = Lineage.random(player.getRandom().nextInt(100));
            data.setRace(race);
            data.setBranch(null);
            if (lineage != null) data.unlock(lineage);
            data.setLineage(lineage);
            // Afinidad magica al azar (nunca la prohibida).
            Element affinity = randomAffinity(player);
            data.learn(affinity);
            player.sendSystemMessage(Component.translatable("message.eternia.affinity",
                    Component.translatable("element.eternia." + affinity.id())));
            PlayerProgress.refresh(player);
            player.setHealth(player.getMaxHealth());
            player.sendSystemMessage(Component.translatable("message.eternia.destiny",
                    Component.translatable("race.eternia." + race.id()),
                    lineage == null ? Component.translatable("message.eternia.none")
                            : Component.translatable("lineage.eternia." + lineage.id())));
        });
    }

    /** Chooses a starting affinity without offering the level-locked forbidden element. */
    public static Element randomAffinity(ServerPlayer player) {
        int index = player.getRandom().nextInt(Element.values().length - 1);
        if (index >= Element.PROHIBIDA.ordinal()) index++;
        return Element.values()[index];
    }

    private Destiny() {}
}
