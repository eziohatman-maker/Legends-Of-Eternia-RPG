package com.eternia.legends.ability;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.race.Race;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Habilidad activa de cada raza. Con el despertar (nivel 40) dura mas y pega mas fuerte. */
public final class Abilities {

    public static void use(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return;
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
            Race race = data.race();
            if (race == null) { say(player, Component.translatable("message.eternia.no_race")); return; }
            if (data.cooldown() > 0) { say(player, Component.translatable("message.eternia.cooldown", data.cooldown())); return; }
            if (data.mana() < race.manaCost) { say(player, Component.translatable("message.eternia.no_mana", race.manaCost)); return; }
            if (!cast(player, race, data)) return;
            data.useAbility(race.manaCost, race.cooldownSeconds);
            Network.sync(player, data);
            Network.look(player, data, true);
            ring(player);
            data.fxTicks = Visuals.DURATION;
            say(player, Component.translatable("ability.eternia." + race.id()));
        });
    }

    private static boolean cast(ServerPlayer player, Race race, PlayerData data) {
        boolean awake = com.eternia.legends.race.Evolution.stage(data.level()) == 3;
        int time = awake ? 300 : 160;
        float power = awake ? 12f : 7f;
        switch (race) {
            case HUMANO -> {
                buff(player, MobEffects.DAMAGE_BOOST, time, 0);
                buff(player, MobEffects.DAMAGE_RESISTANCE, time, 0);
                fx(player, ParticleTypes.CRIT);
            }
            case ELFO -> {
                player.heal(power);
                buff(player, MobEffects.MOVEMENT_SPEED, time, 1);
                fx(player, ParticleTypes.HAPPY_VILLAGER);
            }
            case ELFO_OSCURO -> {
                buff(player, MobEffects.INVISIBILITY, time, 0);
                buff(player, MobEffects.MOVEMENT_SPEED, time, 1);
                fx(player, ParticleTypes.SQUID_INK);
            }
            case DEMONIO -> {
                buff(player, MobEffects.DAMAGE_BOOST, time, 1);
                enemies(player, 5).forEach(e -> e.setSecondsOnFire(awake ? 10 : 5));
                fx(player, ParticleTypes.FLAME);
            }
            case ANGEL -> {
                buff(player, MobEffects.LEVITATION, awake ? 50 : 30, 4);
                buff(player, MobEffects.SLOW_FALLING, time + 100, 0);
                player.heal(power / 2);
                fx(player, ParticleTypes.END_ROD);
            }
            case DRAGONOIDE -> sound(player);   // el chorro lo dibuja y aplica Visuals
            case BESTIA -> {
                enemies(player, 24).forEach(e -> buff(e, MobEffects.GLOWING, time, 0));
                buff(player, MobEffects.MOVEMENT_SPEED, time, 1);
                buff(player, MobEffects.JUMP, time, 1);
                fx(player, ParticleTypes.CLOUD);
            }
            case NO_MUERTO -> {
                List<LivingEntity> targets = enemies(player, 6);
                if (targets.isEmpty()) { say(player, Component.translatable("message.eternia.no_target")); return false; }
                targets.forEach(e -> e.hurt(player.damageSources().indirectMagic(player, player), power));
                player.heal(Math.min(10, 3 * targets.size()));
                fx(player, ParticleTypes.SOUL);
            }
            case ESPIRITU -> {
                Vec3 look = player.getLookAngle();
                for (int d = awake ? 14 : 8; d > 0; d--) {
                    Vec3 offset = look.scale(d);
                    if (player.level().noCollision(player, player.getBoundingBox().move(offset))) {
                        fx(player, ParticleTypes.PORTAL);
                        Vec3 to = player.position().add(offset);
                        player.teleportTo(to.x, to.y, to.z);
                        player.resetFallDistance();
                        return true;
                    }
                }
                say(player, Component.translatable("message.eternia.no_target"));
                return false;
            }
            case ENANO -> {
                buff(player, MobEffects.DAMAGE_RESISTANCE, time, 1);
                buff(player, MobEffects.DIG_SPEED, time, 1);
                fx(player, ParticleTypes.POOF);
            }
        }
        return true;
    }

    /** Dos anillos magicos a los pies. */
    private static void ring(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16;
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX() + Math.cos(a) * 1.6,
                    player.getY() + 0.1, player.getZ() + Math.sin(a) * 1.6, 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.END_ROD, player.getX() + Math.cos(a) * 0.9,
                    player.getY() + 0.1, player.getZ() + Math.sin(a) * 0.9, 1, 0, 0, 0, 0);
        }
    }

    private static List<LivingEntity> enemies(ServerPlayer player, double radius) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius),
                e -> e instanceof Enemy && e.isAlive() && player.hasLineOfSight(e));
    }

    private static void buff(LivingEntity target, MobEffect effect, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    private static void fx(ServerPlayer player, ParticleOptions particle) {
        ((ServerLevel) player.level()).sendParticles(particle,
                player.getX(), player.getY() + 1, player.getZ(), 30, 0.6, 0.8, 0.6, 0.05);
        sound(player);
    }

    private static void sound(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), ModRegistry.SOUND_CAST.get(),
                SoundSource.PLAYERS, 1f, 1f);
    }

    private static void say(ServerPlayer player, Component message) {
        player.displayClientMessage(message, true);
    }

    private Abilities() {}
}
