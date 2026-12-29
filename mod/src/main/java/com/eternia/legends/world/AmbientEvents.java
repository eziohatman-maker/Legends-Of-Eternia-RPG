package com.eternia.legends.world;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.entity.Wisp;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Sparse magical traces appear in named regions; wisps make groves more active. */
@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AmbientEvents {
    @SubscribeEvent
    public static void regionPulse(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || player.tickCount % 120 != 0) return;

        String region = RegionIdentity.at(player.level(), player.blockPosition());
        if (region.isEmpty()) return;

        List<Wisp> wisps = region.equals("moonlit_groves")
                ? player.level().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(12), Wisp::isAlive)
                : List.of();
        if (player.getRandom().nextInt(wisps.isEmpty() ? 12 : 4) != 0) return;

        Vec3 anchor = wisps.isEmpty()
                ? player.position().add(0, 1.2, 0)
                : wisps.get(player.getRandom().nextInt(wisps.size())).position().add(0, 0.6, 0);
        switch (region) {
            case "moonlit_groves" -> {
                player.serverLevel().sendParticles(ParticleTypes.ENCHANT,
                        anchor.x, anchor.y, anchor.z, 4, 0.55, 0.6, 0.55, 0.08);
                player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                        anchor.x, anchor.y + 0.2, anchor.z, wisps.isEmpty() ? 1 : 3, 0.3, 0.5, 0.3, 0.015);
                if (!wisps.isEmpty() && player.getRandom().nextInt(8) == 0) {
                    player.playNotifySound(ModRegistry.SOUND_DISCOVERY.get(), SoundSource.AMBIENT, 0.25f, 1.25f);
                }
            }
            case "stormpeaks" -> {
                player.serverLevel().sendParticles(ParticleTypes.ELECTRIC_SPARK,
                        anchor.x, anchor.y, anchor.z, 4, 0.8, 0.45, 0.8, 0.025);
                player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                        anchor.x, anchor.y, anchor.z, 1, 0.45, 0.2, 0.45, 0.01);
                if (player.getRandom().nextInt(8) == 0) {
                    player.playNotifySound(ModRegistry.SOUND_SPELL_ZAP.get(), SoundSource.AMBIENT, 0.2f, 0.75f);
                }
            }
            case "ember_wastes" -> {
                player.serverLevel().sendParticles(ParticleTypes.FLAME,
                        anchor.x, anchor.y, anchor.z, 2, 0.45, 0.3, 0.45, 0.01);
                player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                        anchor.x, anchor.y + 0.2, anchor.z, 2, 0.55, 0.35, 0.55, 0.005);
                if (player.getRandom().nextInt(8) == 0) {
                    player.playNotifySound(ModRegistry.SOUND_SPELL_FIRE.get(), SoundSource.AMBIENT, 0.2f, 0.7f);
                }
            }
            default -> { }
        }
    }

    private AmbientEvents() {}
}
