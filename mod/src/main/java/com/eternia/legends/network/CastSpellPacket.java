package com.eternia.legends.network;

import com.eternia.legends.magic.Magic;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** A client key can request a slot; the server validates mastery, mana, and cooldowns. */
public record CastSpellPacket(int slot) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(slot);
    }

    public static CastSpellPacket decode(FriendlyByteBuf buf) {
        return new CastSpellPacket(buf.readVarInt());
    }

    public static void handle(CastSpellPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) Magic.cast(player, packet.slot());
    }
}
