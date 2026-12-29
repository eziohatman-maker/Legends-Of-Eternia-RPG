package com.eternia.legends.client;

import com.eternia.legends.player.PlayerData;
import net.minecraft.nbt.CompoundTag;

/** Copia en el cliente de los datos; la usaran el HUD y los menus. */
public final class ClientPlayerData {
    private static final PlayerData DATA = new PlayerData();

    public static void accept(CompoundTag tag) { DATA.load(tag); }

    public static PlayerData get() { return DATA; }

    private ClientPlayerData() {}
}
