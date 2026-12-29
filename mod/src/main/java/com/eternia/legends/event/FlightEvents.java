package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.ability.Visuals;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vuelo con aguante para las razas con alas, y efectos que duran varios ticks. */
@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FlightEvents {

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!player.isAlive()) return;
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            Visuals.tick(player, data);
            flight(player, data);
        });
    }

    private static void flight(ServerPlayer player, PlayerData data) {
        if (player.isCreative() || player.isSpectator()) {
            data.flightGranted = false;
            return;
        }
        var abilities = player.getAbilities();
        int max = data.maxStamina();
        if (max == 0) {
            if (data.flightGranted) stop(player, data);
            return;
        }
        int before = data.stamina;
        if (abilities.flying && data.flightGranted) {
            data.stamina = Math.max(0, data.stamina - 1);
            if (data.stamina == 0) {
                stop(player, data);
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0));
            }
        } else if (player.onGround()) {
            data.stamina = Math.min(max, data.stamina + 2);
        }
        data.stamina = Math.min(data.stamina, max);
        // Para volver a despegar hace falta recuperar una cuarta parte.
        if (!abilities.mayfly && data.stamina >= max / 4) {
            abilities.mayfly = true;
            abilities.setFlyingSpeed(0.035f);
            player.onUpdateAbilities();
            data.flightGranted = true;
        }
        if (before != data.stamina && (player.tickCount % 4 == 0 || data.stamina == max || data.stamina == 0)) {
            Network.sync(player, data);
        }
    }

    private static void stop(ServerPlayer player, PlayerData data) {
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.getAbilities().setFlyingSpeed(0.05f);
        player.onUpdateAbilities();
        data.flightGranted = false;
    }
}
