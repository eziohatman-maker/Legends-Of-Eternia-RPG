package com.eternia.legends.network;

import com.eternia.legends.Eternia;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.race.Evolution;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String VERSION = "4";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Eternia.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        CHANNEL.messageBuilder(SyncPlayerDataPacket.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPlayerDataPacket::encode)
                .decoder(SyncPlayerDataPacket::decode)
                .consumerMainThread(SyncPlayerDataPacket::handle)
                .add();
        CHANNEL.messageBuilder(LookPacket.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(LookPacket::encode)
                .decoder(LookPacket::decode)
                .consumerMainThread(LookPacket::handle)
                .add();
        CHANNEL.messageBuilder(AbilityPacket.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AbilityPacket::encode)
                .decoder(AbilityPacket::decode)
                .consumerMainThread(AbilityPacket::handle)
                .add();
        CHANNEL.messageBuilder(CastSpellPacket.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CastSpellPacket::encode)
                .decoder(CastSpellPacket::decode)
                .consumerMainThread(CastSpellPacket::handle)
                .add();
    }

    /** Muestra la raza a este jugador y a quienes lo ven. */
    public static void look(ServerPlayer player, PlayerData data, boolean casting) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), lookPacket(player, data, casting));
    }

    public static void lookFor(ServerPlayer viewer, ServerPlayer target, PlayerData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), lookPacket(target, data, false));
    }

    private static LookPacket lookPacket(ServerPlayer player, PlayerData data, boolean casting) {
        return new LookPacket(player.getUUID(), data.race() == null ? "" : data.race().id(),
                Evolution.stage(data.level()), casting);
    }

    public static void sendAbility() {
        CHANNEL.sendToServer(new AbilityPacket());
    }

    public static void sendSpell(int slot) {
        CHANNEL.sendToServer(new CastSpellPacket(slot));
    }

    public static void sync(ServerPlayer player, PlayerData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncPlayerDataPacket(data.save()));
    }

    private Network() {}
}
