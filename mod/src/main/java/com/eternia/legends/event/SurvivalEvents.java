package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.world.RegionIdentity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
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
            boolean changed = data.setHeatExposure(heat);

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
            changed |= coldExposure(player, data);
            if (changed && player.tickCount % 40 == 0 || player.tickCount % 100 == 0) {
                Network.sync(player, data);
            }
        });
    }

    private static boolean coldExposure(ServerPlayer player, com.eternia.legends.player.PlayerData data) {
        BlockPos pos = player.blockPosition();
        boolean inStormpeaks = RegionIdentity.at(player.level(), pos).equals("stormpeaks");
        boolean freezing = inStormpeaks && (player.level().getBiome(pos).value().getBaseTemperature() < 0.2f
                || !player.level().isDay());
        boolean exposed = freezing && (player.level().canSeeSky(pos) || player.isInWaterOrRain());
        boolean protectedByGear = player.getItemBySlot(EquipmentSlot.CHEST).is(ModRegistry.FROSTBOUND_MANTLE.get())
                || player.getOffhandItem().is(ModRegistry.STORMGLASS_RING.get())
                || player.hasEffect(MobEffects.FIRE_RESISTANCE);
        boolean protectedByWarmth = exposed && !protectedByGear && nearCampfire(player, pos);

        int cold = data.coldExposure();
        if (exposed) cold += protectedByGear || protectedByWarmth ? -1 : player.isInWaterOrRain() ? 3 : 1;
        else cold -= 2;
        boolean changed = data.setColdExposure(cold);

        boolean protectedFromCold = protectedByGear || protectedByWarmth;
        if (data.coldExposure() >= FATIGUE_THRESHOLD && !protectedFromCold && player.tickCount % 100 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 0, true, false, true));
        }
        if (data.coldExposure() >= DANGER_THRESHOLD && player.tickCount % 100 == 0) {
            player.hurt(player.damageSources().freeze(), 1.0f);
            data.setColdExposure(55);
            player.displayClientMessage(Component.translatable("message.eternia.cold_overload"), true);
            changed = true;
        }
        return changed;
    }

    private static boolean nearCampfire(ServerPlayer player, BlockPos origin) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    var state = player.level().getBlockState(origin.offset(x, y, z));
                    if ((state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE))
                            && state.getValue(CampfireBlock.LIT)) return true;
                }
            }
        }
        return false;
    }

    public static boolean wearingFullSet(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(ModRegistry.EMBERWALKER_HOOD.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModRegistry.EMBERWALKER_TUNIC.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(ModRegistry.EMBERWALKER_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(ModRegistry.EMBERWALKER_BOOTS.get());
    }

    private SurvivalEvents() {}
}
