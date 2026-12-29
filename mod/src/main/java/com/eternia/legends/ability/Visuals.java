package com.eternia.legends.ability;

import com.eternia.legends.player.PlayerData;
import com.eternia.legends.race.Race;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Animacion de cada habilidad a lo largo de 30 ticks. */
public final class Visuals {
    public static final int DURATION = 30;

    public static void tick(ServerPlayer player, PlayerData data) {
        if (data.fxTicks <= 0 || data.race() == null) return;
        int age = DURATION - data.fxTicks--;
        ServerLevel level = (ServerLevel) player.level();
        switch (data.race()) {
            case DRAGONOIDE -> breath(player, level, age);
            case DEMONIO -> wave(player, level, ParticleTypes.FLAME, age);
            case ENANO -> wave(player, level, ParticleTypes.CAMPFIRE_COSY_SMOKE, age);
            case ELFO -> helix(player, level, ParticleTypes.HAPPY_VILLAGER, age);
            case HUMANO -> helix(player, level, dust(1f, 0.8f, 0.2f), age);
            case ELFO_OSCURO -> helix(player, level, dust(0.45f, 0.15f, 0.7f), age);
            case ANGEL -> {
                helix(player, level, ParticleTypes.END_ROD, age);
                level.sendParticles(dust(1f, 1f, 0.85f), player.getX(), player.getY() + 1.5, player.getZ(), 4, 1, 0.5, 1, 0);
            }
            case BESTIA -> wave(player, level, ParticleTypes.CRIT, age);
            case NO_MUERTO -> helix(player, level, ParticleTypes.SOUL, age);
            case ESPIRITU -> level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 1, player.getZ(), 6, 0.3, 0.6, 0.3, 0.01);
        }
    }

    /** Chorro de fuego que sale de la boca, se abre y deja humo. */
    private static void breath(ServerPlayer player, ServerLevel level, int age) {
        Vec3 look = player.getLookAngle();
        Vec3 mouth = player.getEyePosition().add(look.scale(0.6)).add(0, -0.2, 0);
        RandomSource r = player.getRandom();
        for (int i = 0; i < 18; i++) {
            Vec3 dir = look.add((r.nextDouble() - .5) * .45, (r.nextDouble() - .5) * .3, (r.nextDouble() - .5) * .45);
            ParticleOptions p = i < 11 ? ParticleTypes.FLAME : i < 14 ? ParticleTypes.SMALL_FLAME
                    : i < 16 ? dust(1f, 0.45f, 0.05f) : ParticleTypes.SMOKE;
            level.sendParticles(p, mouth.x, mouth.y, mouth.z, 0, dir.x, dir.y, dir.z, 0.45 + r.nextDouble() * 0.35);
        }
        if (age % 6 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1f, 0.6f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(9),
                    e -> e instanceof Enemy && e.isAlive() && player.hasLineOfSight(e))) {
                Vec3 to = e.getBoundingBox().getCenter().subtract(mouth);
                if (to.length() < 9 && to.normalize().dot(look) > 0.85) {
                    e.hurt(player.damageSources().playerAttack(player), 3f);
                    e.setSecondsOnFire(4);
                }
            }
        }
    }

    /** Onda que se expande por el suelo. */
    private static void wave(ServerPlayer player, ServerLevel level, ParticleOptions p, int age) {
        if (age > 15) return;
        double radius = 0.5 + age * 0.4;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12 + age * 0.1;
            level.sendParticles(p, player.getX() + Math.cos(a) * radius, player.getY() + 0.2,
                    player.getZ() + Math.sin(a) * radius, 1, 0, 0, 0, 0);
        }
    }

    /** Doble espiral que sube por el cuerpo. */
    private static void helix(ServerPlayer player, ServerLevel level, ParticleOptions p, int age) {
        for (int side = 0; side < 2; side++) {
            for (int step = 0; step < 3; step++) {
                double t = age + step / 3.0;
                double a = t * 0.55 + side * Math.PI;
                level.sendParticles(p, player.getX() + Math.cos(a) * 0.9, player.getY() + t * 0.08,
                        player.getZ() + Math.sin(a) * 0.9, 1, 0, 0, 0, 0);
            }
        }
    }

    private static DustParticleOptions dust(float r, float g, float b) {
        return new DustParticleOptions(new Vector3f(r, g, b), 1.3f);
    }

    private Visuals() {}
}
