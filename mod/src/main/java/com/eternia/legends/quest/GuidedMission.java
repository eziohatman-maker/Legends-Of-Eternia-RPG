package com.eternia.legends.quest;

import java.util.Locale;

/** Small server-owned story and repeatable contracts shown by the Wayfarer. */
public enum GuidedMission {
    GROVE_TRAIL(Objective.ENTER_REGION, "moonlit_groves", 1, 1, 180, "arcane_essence", 2, false),
    SHARD_HARVEST(Objective.COLLECT_SHARDS, "crystal_shard", 4, 3, 260, "eternal_crystal", 1, false),
    ANCIENT_RUIN(Objective.FIND_RUIN, "ruin", 1, 7, 400, "elder_sigil", 1, false),
    SHRINE_CALL(Objective.AWAKEN_SHRINE, "elder_shrine_regions", 1, 10, 800, "arcane_tome", 1, false),
    SENTINEL_HUNT(Objective.DEFEAT_SENTINEL, "elder_shrine_regions", 1, 15, 1500, "astral_glaive", 1, false),
    STALKER_BOUNTY(Objective.HUNT_STALKERS, "stormpeaks", 3, 2, 200, "crystal_shard", 2, true),
    STORMPEAKS_SURVIVAL(Objective.SURVIVE_COLD, "stormpeaks", 1, 4, 350, "stormglass_ring", 1, true),
    FORGOTTEN_ARCHIVE(Objective.FIND_ARCHIVE, "stormpeaks", 1, 6, 500, "astral_relic", 1, false);

    public enum Objective {
        ENTER_REGION,
        COLLECT_SHARDS,
        FIND_RUIN,
        AWAKEN_SHRINE,
        DEFEAT_SENTINEL,
        HUNT_STALKERS,
        SURVIVE_COLD,
        FIND_ARCHIVE
    }

    public final Objective objective;
    public final String target;
    public final int goal;
    public final int requiredLevel;
    public final int experience;
    public final String rewardItem;
    public final int rewardCount;
    public final boolean repeatable;

    GuidedMission(Objective objective, String target, int goal, int requiredLevel,
                  int experience, String rewardItem, int rewardCount, boolean repeatable) {
        this.objective = objective;
        this.target = target;
        this.goal = goal;
        this.requiredLevel = requiredLevel;
        this.experience = experience;
        this.rewardItem = rewardItem;
        this.rewardCount = rewardCount;
        this.repeatable = repeatable;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public static GuidedMission byId(String id) {
        for (GuidedMission mission : values()) if (mission.id().equals(id)) return mission;
        return null;
    }
}
