package com.eternia.legends.quest;

import com.eternia.legends.Eternia;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.player.PlayerProgress;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class GuidedMissions {
    private static final String LANDMARK_TAG = "eternia_landmark";
    private static final int MAIN_MISSION_COUNT = 5;

    public static void talk(ServerPlayer player) {
        PlayerData data = data(player);
        player.sendSystemMessage(Component.translatable("mission.eternia.greeting")
                .withStyle(ChatFormatting.AQUA));
        GuidedMission active = GuidedMission.byId(data.guidedMission);
        if (active != null) {
            player.sendSystemMessage(Component.translatable("mission.eternia.active",
                    Component.translatable(titleKey(active))).withStyle(ChatFormatting.GOLD));
            player.sendSystemMessage(Component.translatable(descriptionKey(active)));
            player.sendSystemMessage(Component.translatable("mission.eternia.progress",
                    data.guidedMissionProgress, active.goal));
            if (data.guidedMissionReady) {
                player.sendSystemMessage(action("mission.eternia.claim", "/eternia mision reclamar"));
            } else if (data.hasGuidedWaypoint) {
                player.sendSystemMessage(Component.translatable("mission.eternia.follow"));
                player.sendSystemMessage(Component.translatable("mission.eternia.region_hint")
                        .withStyle(ChatFormatting.GRAY));
                if (active.objective == GuidedMission.Objective.FIND_RUIN) {
                    player.sendSystemMessage(Component.translatable("mission.eternia.ruin_hint")
                            .withStyle(ChatFormatting.GRAY));
                }
            }
            player.sendSystemMessage(action("mission.eternia.abandon", "/eternia mision abandonar"));
            return;
        }

        GuidedMission main = nextMain(data);
        if (main != null) offer(player, data, main);
        boolean hasSideOffer = false;
        for (GuidedMission mission : GuidedMission.values()) {
            boolean sideMission = mission.ordinal() >= MAIN_MISSION_COUNT;
            if (sideMission && data.level() >= mission.requiredLevel
                    && (mission.repeatable || isAvailable(data, mission))) {
                offer(player, data, mission);
                hasSideOffer = true;
            }
        }
        if (main == null && !hasSideOffer) {
            player.sendSystemMessage(Component.translatable("mission.eternia.all_done"));
        }
    }

    private static void offer(ServerPlayer player, PlayerData data, GuidedMission mission) {
        player.sendSystemMessage(Component.translatable("mission.eternia.offer",
                Component.translatable(titleKey(mission))).withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.translatable(descriptionKey(mission)));
        player.sendSystemMessage(Component.translatable("mission.eternia.required_level", mission.requiredLevel));
        if (data.level() >= mission.requiredLevel) {
            player.sendSystemMessage(action("mission.eternia.accept",
                    "/eternia mision aceptar " + mission.id()));
        }
    }

    public static boolean accept(ServerPlayer player, String id) {
        PlayerData data = data(player);
        if (!data.guidedMission.isEmpty()) return fail(player, "mission.eternia.already_active");
        GuidedMission mission = GuidedMission.byId(id);
        if (mission == null || !isAvailable(data, mission)) return fail(player, "mission.eternia.not_available");
        if (data.level() < mission.requiredLevel) {
            player.sendSystemMessage(Component.translatable("mission.eternia.level_required",
                    mission.requiredLevel));
            return false;
        }

        BlockPos target = findRegionTarget(player.serverLevel(), player.blockPosition(), regionFor(mission));
        if (target == null) return fail(player, "mission.eternia.no_waypoint");

        data.guidedMission = mission.id();
        data.guidedMissionProgress = 0;
        data.guidedMissionReady = false;
        data.setGuidedWaypoint(target);
        Network.sync(player, data);
        player.sendSystemMessage(Component.translatable("mission.eternia.started",
                Component.translatable(titleKey(mission))).withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static void tick(ServerPlayer player, PlayerData data) {
        GuidedMission mission = GuidedMission.byId(data.guidedMission);
        if (mission == null || data.guidedMissionReady) return;
        switch (mission.objective) {
            case ENTER_REGION -> {
                if (com.eternia.legends.world.RegionIdentity.at(player.level(), player.blockPosition())
                        .equals(mission.target)) complete(player, data, mission);
            }
            case COLLECT_SHARDS -> collectShards(player, data, mission);
            case FIND_RUIN -> findLandmark(player, data, mission, "ruin");
            case SURVIVE_COLD -> {
                if (data.coldExposure() >= 60) complete(player, data, mission);
            }
            case FIND_ARCHIVE -> findLandmark(player, data, mission, "forgotten_archive");
            case AWAKEN_SHRINE, DEFEAT_SENTINEL, HUNT_STALKERS -> { }
        }
    }

    private static void collectShards(ServerPlayer player, PlayerData data, GuidedMission mission) {
        int held = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModRegistry.CRYSTAL_SHARD.get())) held += stack.getCount();
        }
        int progress = Math.min(mission.goal, held);
        if (progress != data.guidedMissionProgress) {
            data.guidedMissionProgress = progress;
            Network.sync(player, data);
        }
        if (held < mission.goal
                || !com.eternia.legends.world.RegionIdentity.at(player.level(), player.blockPosition())
                .equals("stormpeaks")) return;
        removeItems(player, ModRegistry.CRYSTAL_SHARD.get(), mission.goal);
        complete(player, data, mission);
    }

    private static void removeItems(ServerPlayer player, Item item, int count) {
        int left = count;
        for (ItemStack stack : player.getInventory().items) {
            if (left <= 0) break;
            if (!stack.is(item)) continue;
            int removed = Math.min(left, stack.getCount());
            stack.shrink(removed);
            left -= removed;
        }
        player.getInventory().setChanged();
    }

    private static void findLandmark(ServerPlayer player, PlayerData data, GuidedMission mission, String site) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int chunkX = origin.getX() >> 4;
        int chunkZ = origin.getZ() >> 4;
        for (int x = chunkX - 1; x <= chunkX + 1; x++) {
            for (int z = chunkZ - 1; z <= chunkZ + 1; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (!isLandmark(blockEntity, site)) continue;
                    BlockPos sitePos = blockEntity.getBlockPos();
                    if (sitePos.distSqr(origin) > 18 * 18) continue;
                    data.setGuidedWaypoint(sitePos);
                    complete(player, data, mission);
                    return;
                }
            }
        }
    }

    private static boolean isLandmark(BlockEntity blockEntity, String site) {
        if (site.equals(blockEntity.getPersistentData().getString(LANDMARK_TAG))) return true;
        if (!(blockEntity instanceof RandomizableContainerBlockEntity)) return false;
        String oldLootTable = blockEntity.saveWithFullMetadata().getString("LootTable");
        return oldLootTable.equals(Eternia.MODID + ":chests/" + site);
    }

    public static void onKill(ServerPlayer player, LivingEntity victim) {
        PlayerData data = data(player);
        GuidedMission mission = GuidedMission.byId(data.guidedMission);
        if (mission == null || data.guidedMissionReady) return;
        if (mission.objective == GuidedMission.Objective.HUNT_STALKERS
                && victim.getType() == ModRegistry.STALKER.get()
                && com.eternia.legends.world.RegionIdentity.at(victim.level(), victim.blockPosition())
                .equals("stormpeaks")) {
            increment(player, data, mission);
        } else if (mission.objective == GuidedMission.Objective.DEFEAT_SENTINEL
                && victim.getType() == ModRegistry.ELDER_GOLEM.get()) {
            complete(player, data, mission);
        }
    }

    public static void onShrineActivated(ServerPlayer player, BlockPos shrine) {
        PlayerData data = data(player);
        GuidedMission mission = GuidedMission.byId(data.guidedMission);
        if (mission == null || mission.objective != GuidedMission.Objective.AWAKEN_SHRINE
                || data.guidedMissionReady) return;
        data.setGuidedWaypoint(shrine);
        complete(player, data, mission);
    }

    private static void increment(ServerPlayer player, PlayerData data, GuidedMission mission) {
        data.guidedMissionProgress = Math.min(mission.goal, data.guidedMissionProgress + 1);
        if (data.guidedMissionProgress >= mission.goal) complete(player, data, mission);
        else Network.sync(player, data);
    }

    private static void complete(ServerPlayer player, PlayerData data, GuidedMission mission) {
        if (data.guidedMissionReady) return;
        data.guidedMissionProgress = mission.goal;
        data.guidedMissionReady = true;
        Network.sync(player, data);
        player.sendSystemMessage(Component.translatable("mission.eternia.ready",
                Component.translatable(titleKey(mission))).withStyle(ChatFormatting.YELLOW));
    }

    public static boolean claim(ServerPlayer player) {
        PlayerData data = data(player);
        GuidedMission mission = GuidedMission.byId(data.guidedMission);
        if (mission == null || !data.guidedMissionReady) return fail(player, "mission.eternia.not_ready");

        if (!mission.repeatable) data.guidedMissionCompleted |= 1 << mission.ordinal();
        data.guidedMission = "";
        data.guidedMissionProgress = 0;
        data.guidedMissionReady = false;
        data.setGuidedWaypoint(null);
        Network.sync(player, data);

        player.getInventory().placeItemBackInInventory(reward(mission));
        PlayerProgress.grantXp(player, mission.experience);
        player.sendSystemMessage(Component.translatable("mission.eternia.claimed",
                Component.translatable(titleKey(mission)), mission.experience).withStyle(ChatFormatting.GREEN));
        return true;
    }

    public static boolean abandon(ServerPlayer player) {
        PlayerData data = data(player);
        if (GuidedMission.byId(data.guidedMission) == null) return fail(player, "mission.eternia.not_active");
        data.guidedMission = "";
        data.guidedMissionProgress = 0;
        data.guidedMissionReady = false;
        data.setGuidedWaypoint(null);
        Network.sync(player, data);
        player.sendSystemMessage(Component.translatable("mission.eternia.abandoned"));
        return true;
    }

    public static boolean follow(ServerPlayer player) {
        if (GuidedMission.byId(data(player).guidedMission) == null) {
            return fail(player, "mission.eternia.not_active");
        }
        talk(player);
        return true;
    }

    private static ItemStack reward(GuidedMission mission) {
        Item item = switch (mission.rewardItem) {
            case "arcane_essence" -> ModRegistry.ARCANE_ESSENCE.get();
            case "eternal_crystal" -> ModRegistry.ETERNAL_CRYSTAL.get();
            case "elder_sigil" -> ModRegistry.ELDER_SIGIL.get();
            case "arcane_tome" -> ModRegistry.TOME.get();
            case "astral_glaive" -> ModRegistry.ASTRAL_GLAIVE.get();
            case "crystal_shard" -> ModRegistry.CRYSTAL_SHARD.get();
            case "stormglass_ring" -> ModRegistry.STORMGLASS_RING.get();
            case "astral_relic" -> ModRegistry.ASTRAL_RELIC.get();
            default -> throw new IllegalStateException("Unknown guided mission reward " + mission.rewardItem);
        };
        return new ItemStack(item, mission.rewardCount);
    }

    private static boolean isAvailable(PlayerData data, GuidedMission mission) {
        if (mission.repeatable) return data.level() >= mission.requiredLevel;
        if (mission.ordinal() < MAIN_MISSION_COUNT) return nextMain(data) == mission;
        return (data.guidedMissionCompleted & (1 << mission.ordinal())) == 0;
    }

    public static GuidedMission nextMain(PlayerData data) {
        for (int i = 0; i < MAIN_MISSION_COUNT; i++) {
            GuidedMission mission = GuidedMission.values()[i];
            if ((data.guidedMissionCompleted & (1 << mission.ordinal())) == 0) return mission;
        }
        return null;
    }

    private static BlockPos findRegionTarget(ServerLevel level, BlockPos origin, String region) {
        TagKey<Biome> tag = TagKey.create(Registries.BIOME,
                new ResourceLocation(Eternia.MODID, region));
        var result = level.findClosestBiome3d(holder -> holder.is(tag), origin, 8192, 24, 48);
        return result == null ? null : result.getFirst();
    }

    private static String regionFor(GuidedMission mission) {
        return switch (mission.objective) {
            case ENTER_REGION -> mission.target;
            case COLLECT_SHARDS, HUNT_STALKERS, SURVIVE_COLD, FIND_ARCHIVE -> "stormpeaks";
            case FIND_RUIN, AWAKEN_SHRINE, DEFEAT_SENTINEL -> "elder_shrine_regions";
        };
    }

    private static boolean fail(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable(key).withStyle(ChatFormatting.RED));
        return false;
    }

    private static PlayerData data(ServerPlayer player) {
        return player.getCapability(PlayerDataProvider.CAPABILITY)
                .orElseThrow(() -> new IllegalStateException("PlayerData capability missing"));
    }

    private static String titleKey(GuidedMission mission) {
        return "mission.eternia." + mission.id() + ".title";
    }

    private static String descriptionKey(GuidedMission mission) {
        return "mission.eternia." + mission.id() + ".description";
    }

    private static MutableComponent action(String labelKey, String command) {
        return Component.literal("[")
                .append(Component.translatable(labelKey))
                .append("]")
                .withStyle(style -> style.withColor(ChatFormatting.GOLD)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private GuidedMissions() {}
}
