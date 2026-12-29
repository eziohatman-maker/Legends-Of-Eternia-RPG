package com.eternia.legends.entity;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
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

}
