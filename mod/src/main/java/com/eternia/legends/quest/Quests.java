package com.eternia.legends.quest;

import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.network.Network;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.player.PlayerProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Quests {

    public static void progress(ServerPlayer player, Quest.Type type) {
        player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> advance(player, data, type));
    }

    private static void advance(ServerPlayer player, PlayerData data, Quest.Type type) {
        Quest quest = Quest.at(data.quest);
        if (quest == null || quest.type != type) return;
        if (++data.questProgress >= quest.goal) {
            data.quest++;
            data.questProgress = 0;
            player.sendSystemMessage(Component.translatable("message.eternia.quest_done",
                    Component.translatable("quest.eternia." + quest.id()), quest.xp));
            reward(player, quest);
            PlayerProgress.grantXp(player, quest.xp);
        }
        Network.sync(player, data);
    }

    private static void reward(ServerPlayer player, Quest quest) {
        Item item = switch (quest) {
            case CAZADOR, ARCHIMAGO -> ModRegistry.TOME.get();
            case APRENDIZ, VETERANO -> ModRegistry.ETERNAL_CRYSTAL.get();
            case ACECHADORES -> ModRegistry.DESTINY_ORB.get();
            case MATADRAGONES -> ModRegistry.ANCIENT_HEART.get();
            case LEYENDA -> ModRegistry.GOLEM_CORE.get();
            case ESTELAR -> ModRegistry.ELDER_SIGIL.get();
            case DESPERTAR -> ModRegistry.ASTRAL_RELIC.get();
            case HEREDERO -> ModRegistry.ASTRAL_GLAIVE.get();
        };
        player.getInventory().placeItemBackInInventory(new ItemStack(item, 1));
    }

    private Quests() {}
}
