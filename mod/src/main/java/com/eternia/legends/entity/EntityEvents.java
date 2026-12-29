package com.eternia.legends.entity;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EntityEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModRegistry.STALKER.get(), CrystalStalker.attributes().build());
        event.put(ModRegistry.STAG.get(), MoonStag.attributes().build());
        event.put(ModRegistry.GOLEM.get(), AncientGolem.attributes().build());
        event.put(ModRegistry.ELDER_GOLEM.get(), ElderGolem.attributes().build());
        event.put(ModRegistry.DRAGONLING.get(), Dragonling.attributes().build());
        event.put(ModRegistry.WISP.get(), Wisp.attributes().build());
    }

    @SubscribeEvent
    public static void placements(SpawnPlacementRegisterEvent event) {
        event.register(ModRegistry.STALKER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModRegistry.STAG.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModRegistry.DRAGONLING.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModRegistry.WISP.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    public static void aspectDamage(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof VariantCreature attacker) {
            LivingEntity target = event.getEntity();
            switch (attacker.getEterniaAspect()) {
                case EMBER -> target.setSecondsOnFire(4);
                case FROST -> target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                case STORM -> {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.WEAKNESS, 60, 0));
                    target.hurtMarked = true;
                }
                case RARE -> event.setAmount(event.getAmount() * 1.15f);
                case ANCESTRAL -> {
                    event.setAmount(event.getAmount() * 1.3f);
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 0));
                }
                case COMMON -> {}
            }
            if (attacker instanceof Mob mob && mob.level() instanceof net.minecraft.server.level.ServerLevel level
                    && attacker.getEterniaAspect() != CreatureAspect.COMMON) {
                CreatureAspect aspect = attacker.getEterniaAspect();
                level.sendParticles(aspect.particles(), target.getX(), target.getY() + target.getBbHeight() * 0.5,
                        target.getZ(), 8, 0.25, 0.3, 0.25, 0.02);
            }
        }
        if (event.getEntity() instanceof VariantCreature defender
                && defender.getEterniaAspect() == CreatureAspect.ANCESTRAL) {
            event.setAmount(event.getAmount() * 0.82f);
        }
    }

    @SubscribeEvent
    public static void aspectDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof VariantCreature variant)) return;
        CreatureAspect aspect = variant.getEterniaAspect();
        if (aspect == CreatureAspect.COMMON) return;
        int count = aspect == CreatureAspect.ANCESTRAL ? 4 : aspect == CreatureAspect.RARE ? 2 : 1;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(event.getEntity().level(),
                event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                new net.minecraft.world.item.ItemStack(ModRegistry.ARCANE_ESSENCE.get(), count)));
        if (aspect == CreatureAspect.ANCESTRAL && !(event.getEntity() instanceof ElderGolem)) {
            event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(event.getEntity().level(),
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new net.minecraft.world.item.ItemStack(ModRegistry.ASTRAL_RELIC.get())));
        }
    }
}
