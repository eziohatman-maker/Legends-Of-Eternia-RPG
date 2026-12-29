package com.eternia.legends.network;

import com.eternia.legends.ability.Abilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** El cliente solo pide usar la habilidad; el servidor valida todo. */
public record AbilityPacket() {
    public void encode(FriendlyByteBuf buf) {}

    public static AbilityPacket decode(FriendlyByteBuf buf) { return new AbilityPacket(); }

    public static void handle(AbilityPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) Abilities.use(player);
    }
}
