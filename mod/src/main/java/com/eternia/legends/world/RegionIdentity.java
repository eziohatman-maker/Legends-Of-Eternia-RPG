package com.eternia.legends.world;

import com.eternia.legends.player.PlayerData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.Level;

/** Announces the named magical regions while leaving vanilla biomes intact. */
public final class RegionIdentity {
    public static void update(ServerPlayer player, PlayerData data) {
        String id = at(player.level(), player.blockPosition());
        if (id.equals(data.regionId())) return;
        data.setRegionId(id);
        if (!id.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.eternia.region_entered",
                    Component.translatable("region.eternia." + id)), true);
        }
    }

    public static String at(Level level, BlockPos pos) {
        var holder = level.getBiome(pos);
        String id = holder.is(BiomeTags.IS_MOUNTAIN) ? "stormpeaks"
                : holder.is(BiomeTags.IS_FOREST) ? "moonlit_groves"
                : holder.is(BiomeTags.IS_BADLANDS) || holder.is(BiomeTags.IS_SAVANNA) ? "ember_wastes"
                : "";
        return id;
    }

    private RegionIdentity() {}
}
