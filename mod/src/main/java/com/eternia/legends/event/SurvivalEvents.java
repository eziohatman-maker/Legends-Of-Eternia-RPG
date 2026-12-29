package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.world.RegionIdentity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SurvivalEvents {
    private static final int FATIGUE_THRESHOLD = 60;
    private static final int DANGER_THRESHOLD = 100;

    @SubscribeEvent
    public static void heatExposure(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.tickCount % 20 != 0
                || !(event.player instanceof ServerPlayer player) || !player.isAlive()
                || player.isSpectator() || player.isCreative()) return;

        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            BlockPos pos = player.blockPosition();
            boolean inEmberWastes = RegionIdentity.at(player.level(), pos).equals("ember_wastes");
            boolean exposed = inEmberWastes && player.level().isDay() && !player.level().isRaining()
                    && player.level().canSeeSky(pos) && !player.isInWaterOrRain();
            boolean armorSet = wearingFullSet(player);
            boolean amulet = player.getOffhandItem().is(ModRegistry.WAYFINDER_AMULET.get());
            boolean fireproof = player.hasEffect(MobEffects.FIRE_RESISTANCE);
            boolean protectedFromHeat = armorSet || amulet || fireproof;

            int heat = data.heatExposure();
            if (exposed) heat += protectedFromHeat ? -1 : 1;
            else heat -= player.isInWaterOrRain() ? 5 : protectedFromHeat ? 4 : 2;
            data.setHeatExposure(heat);

            if (data.heatExposure() >= FATIGUE_THRESHOLD && !protectedFromHeat
                    && player.tickCount % 100 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, true, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0, true, false, true));
            }
            if (data.heatExposure() >= DANGER_THRESHOLD && player.tickCount % 100 == 0) {
                if (!fireproof) player.hurt(player.damageSources().onFire(), 1.0f);
                data.setHeatExposure(55);
                player.displayClientMessage(Component.translatable("message.eternia.heat_overload"), true);
            }
            if (player.tickCount % 100 == 0) Network.sync(player, data);
        });
    }

    public static boolean wearingFullSet(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModRegistry.EMBERWALKER_HOOD.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModRegistry.EMBERWALKER_TUNIC.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModRegistry.EMBERWALKER_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModRegistry.EMBERWALKER_BOOTS.get());
    }

    private SurvivalEvents() {}
}
