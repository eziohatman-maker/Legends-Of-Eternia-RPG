package com.eternia.legends.player;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.race.Lineage;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

/** Punto unico para modificar el progreso en el servidor. Las fases siguientes usan esta clase. */
public final class PlayerProgress {

    public static void grantXp(ServerPlayer player, int amount) {
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            if (data.addXp(amount) > 0) {
                player.sendSystemMessage(Component.translatable(
                        "message.eternia.level_up", data.level(), data.points()));
                player.level().playSound(null, player.blockPosition(),
                        ModRegistry.SOUND_LEVEL_UP.get(), SoundSource.PLAYERS, 1f, 1f);
                if (data.level() >= Lineage.ANTIGUO.goal && data.unlock(Lineage.ANTIGUO)) {
                    announce(player, Lineage.ANTIGUO);
                }
                StatEffects.apply(player, data);
                Network.look(player, data, false);
            }
            Network.sync(player, data);
        });
    }

    public static void announce(ServerPlayer player, Lineage lineage) {
        player.sendSystemMessage(Component.translatable("message.eternia.lineage_found",
                Component.translatable("lineage.eternia." + lineage.id())));
        player.playNotifySound(ModRegistry.SOUND_DISCOVERY.get(), SoundSource.PLAYERS, 1f, 1f);
    }

    public static void refresh(ServerPlayer player) {
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            StatEffects.apply(player, data);
            Network.sync(player, data);
            Network.look(player, data, false);
        });
    }

    private PlayerProgress() {}
}
