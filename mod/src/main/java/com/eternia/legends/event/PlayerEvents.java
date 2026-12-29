package com.eternia.legends.event;

import com.eternia.legends.Eternia;
import com.eternia.legends.command.EterniaCommand;
import com.eternia.legends.network.Network;
import com.eternia.legends.core.ModRegistry;
import com.eternia.legends.magic.Element;
import com.eternia.legends.player.Destiny;
import com.eternia.legends.quest.Quest;
import com.eternia.legends.quest.GuidedMissions;
import com.eternia.legends.quest.Quests;
import com.eternia.legends.world.RegionIdentity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import com.eternia.legends.player.PlayerDataProvider;
import com.eternia.legends.player.PlayerProgress;
import com.eternia.legends.player.Progression;
import com.eternia.legends.race.Lineage;
import com.eternia.legends.race.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PlayerEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerDataProvider provider = new PlayerDataProvider();
            event.addCapability(new ResourceLocation(Eternia.MODID, "player_data"), provider);
            event.addListener(provider::invalidate);
        }
    }

    /** Conserva el progreso al morir o al volver del End. */
    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PlayerDataProvider.CAPABILITY).ifPresent(old ->
                event.getEntity().getCapability(PlayerDataProvider.CAPABILITY)
                        .ifPresent(fresh -> fresh.load(old.save())));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerProgress.refresh(player);
            player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
                if (data.race() == null) Destiny.roll(player);
                // Personajes creados antes de la magia.
                if (!data.hasMagic()) {
                    data.learn(Destiny.randomAffinity(player));
                }
                if (!data.gotGrimoire) {
                    data.gotGrimoire = true;
                    player.getInventory().placeItemBackInInventory(new ItemStack(ModRegistry.GRIMOIRE.get()));
                }
                Network.sync(player, data);
            });
        }
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerProgress.refresh(player);
            if (!event.isEndConquered()) player.setHealth(player.getMaxHealth());
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerProgress.refresh(player);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void kill(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player) return;
        if (event.getSource().getEntity() instanceof ServerPlayer player) {
            LivingEntity victim = event.getEntity();
            player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
                if (victim.getMobType() == MobType.UNDEAD) discover(player, data.countKill(Lineage.SEGADOR), Lineage.SEGADOR);
                if (victim.getType() == EntityType.BLAZE) discover(player, data.countKill(Lineage.LLAMA), Lineage.LLAMA);
                if (victim.getType() == EntityType.ENDERMAN) discover(player, data.countKill(Lineage.VACIO), Lineage.VACIO);
                if (victim.getType() == EntityType.ENDER_DRAGON) discover(player, data.countKill(Lineage.DRACONICO), Lineage.DRACONICO);
                int xp = Progression.killXp(victim.getMaxHealth());
                if (data.race() == Race.HUMANO) xp += Math.max(1, xp / 10);
                PlayerProgress.grantXp(player, xp);
                if (victim instanceof Enemy) Quests.progress(player, Quest.Type.KILL);
                if (victim.getType() == ModRegistry.STALKER.get()) Quests.progress(player, Quest.Type.STALKER);
                if (victim.getType() == ModRegistry.DRAGONLING.get()) Quests.progress(player, Quest.Type.DRAGONLING);
                if (victim.getType() == ModRegistry.GOLEM.get()) Quests.progress(player, Quest.Type.GOLEM);
                if (victim.getType() == ModRegistry.ELDER_GOLEM.get()) Quests.progress(player, Quest.Type.WARDEN);
            });
            GuidedMissions.onKill(player, victim);
        }
    }

    private static void discover(ServerPlayer player, boolean isNew, Lineage lineage) {
        if (isNew) PlayerProgress.announce(player, lineage);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player instanceof ServerPlayer player && player.isAlive() && player.tickCount % 20 == 0) {
            player.getCapability(PlayerDataProvider.CAPABILITY).ifPresent(data -> {
                RegionIdentity.update(player, data);
                GuidedMissions.tick(player, data);
                boolean changed = data.tickCooldown();
                float relicBonus = player.getOffhandItem().is(ModRegistry.ASTRAL_RELIC.get()) ? 1.0f : 0.0f;
                if (data.regenMana(relicBonus) || changed) Network.sync(player, data);
            });
        }
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            target.getCapability(PlayerDataProvider.CAPABILITY)
                    .ifPresent(data -> Network.lookFor(viewer, target, data));
        }
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        EterniaCommand.register(event.getDispatcher());
    }
}
