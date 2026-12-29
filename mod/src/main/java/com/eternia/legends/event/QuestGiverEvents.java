package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.quest.GuidedMissions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class QuestGiverEvents {
    private static final String QUESTGIVER_TAG = "EterniaQuestgiver";

    @SubscribeEvent
    public static void talk(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getTarget() instanceof Villager villager)
                || !isQuestgiver(villager)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (event.getEntity() instanceof ServerPlayer player) GuidedMissions.talk(player);
    }

    public static boolean isQuestgiver(Villager villager) {
        if (villager.getPersistentData().getBoolean(QUESTGIVER_TAG)) return true;
        Component name = villager.getCustomName();
        return name != null && name.getContents() instanceof TranslatableContents translated
                && "npc.eternia.wayfarer".equals(translated.getKey());
    }

    public static void markQuestgiver(Villager villager) {
        villager.getPersistentData().putBoolean(QUESTGIVER_TAG, true);
    }

    private QuestGiverEvents() {}
}
