package com.eternia.legends.world;

import com.eternia.legends.player.PlayerData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;

/** Announces the named magical regions while leaving vanilla biomes intact. */
public final class RegionIdentity {
    public static void update(ServerPlayer player, PlayerData data) {
        var holder = player.level().getBiome(player.blockPosition());
        String id = holder.is(BiomeTags.IS_MOUNTAIN) ? "stormpeaks"
                : holder.is(BiomeTags.IS_FOREST) ? "moonlit_groves"
                : holder.is(BiomeTags.IS_BADLANDS) || holder.is(BiomeTags.IS_SAVANNA) ? "ember_wastes"
                : "";
        if (id.equals(data.regionId())) return;
        data.setRegionId(id);
        if (!id.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.eternia.region_entered",
                    Component.translatable("region.eternia." + id)), true);
        }
    }

    private RegionIdentity() {}
}
