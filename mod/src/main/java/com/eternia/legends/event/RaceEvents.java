package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.race.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Pasivas y debilidades de cada raza. */
@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RaceEvents {

    private static Race raceOf(Object entity) {
        if (!(entity instanceof ServerPlayer player)) return null;
        return player.getCapability(PlayerDataProvider.CAPABILITY).resolve().map(PlayerData::race).orElse(null);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.tickCount % 40 != 0) return;
        if (!(event.player instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()) return;
        Race race = raceOf(player);
        if (race == null) return;

        Level level = player.level();
        BlockPos pos = player.blockPosition();
        boolean sunlit = level.isDay() && !level.isRaining() && level.canSeeSky(pos);
        boolean vulnerable = !player.isCreative();

        switch (race) {
            case ELFO -> {
                if (level.getBiome(pos).is(BiomeTags.IS_FOREST)) passive(player, MobEffects.REGENERATION, 0);
            }
            case ELFO_OSCURO -> {
                passive(player, MobEffects.NIGHT_VISION, 0);
                if (sunlit && vulnerable) passive(player, MobEffects.WEAKNESS, 0);
            }
            case DEMONIO -> {
                passive(player, MobEffects.FIRE_RESISTANCE, 0);
                if (vulnerable && player.isInWaterOrRain()) player.hurt(player.damageSources().drown(), 1f);
            }
            case DRAGONOIDE -> {
                if (vulnerable && level.getBiome(pos).value().getBaseTemperature() < 0.2f) {
                    passive(player, MobEffects.MOVEMENT_SLOWDOWN, 0);
                }
            }
            case BESTIA -> passive(player, MobEffects.NIGHT_VISION, 0);
            case NO_MUERTO -> {
                passive(player, MobEffects.WATER_BREATHING, 0);
                if (vulnerable && sunlit && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                    player.setSecondsOnFire(3);
                }
            }
            case ENANO -> {
                if (pos.getY() < 50) passive(player, MobEffects.DIG_SPEED, 0);
            }
            default -> {}
        }
    }

    private static void passive(ServerPlayer player, MobEffect effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, 300, amplifier, true, false, false));
    }

    @SubscribeEvent
    public static void fall(LivingFallEvent event) {
        Race race = raceOf(event.getEntity());
        if (race == Race.ANGEL || race == Race.ESPIRITU) event.setDamageMultiplier(0f);
    }

    @SubscribeEvent
    public static void effects(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() == MobEffects.POISON && raceOf(event.getEntity()) == Race.NO_MUERTO) {
            event.setResult(Event.Result.DENY);
        }
    }
}
