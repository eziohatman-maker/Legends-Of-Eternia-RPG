package com.eternia.legends.network;

import com.eternia.legends.client.ClientLooks;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record LookPacket(UUID player, String race, int stage, boolean casting) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(player);
        buf.writeUtf(race);
        buf.writeVarInt(stage);
        buf.writeBoolean(casting);
    }

    public static LookPacket decode(FriendlyByteBuf buf) {
        return new LookPacket(buf.readUUID(), buf.readUtf(), buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(LookPacket p, Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientLooks.accept(p.player(), p.race(), p.stage(), p.casting()));
    }
}
