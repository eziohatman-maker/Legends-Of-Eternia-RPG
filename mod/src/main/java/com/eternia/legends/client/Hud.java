package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.magic.Element;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.Progression;
import com.eternia.legends.quest.Quest;
import com.eternia.legends.quest.GuidedMission;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Interfaz RPG: orbes de vida y mana, barra rapida propia, barra de hechizos, experiencia,
 * objetivo y mision. La barra rapida conserva las medidas originales para poder tocarla.
 */
public final class Hud {
    private static final int ORB = 40;
    private static int lastLevel = -1;
    private static long levelUpAt;
    private static Element lastElement;
    private static int lastSpell;
    private static long switchedAt;

    private static ResourceLocation gui(String name) {
        return new ResourceLocation(Eternia.MODID, "textures/gui/" + name + ".png");
    }

    private static void render(ForgeGui forge, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) return;
        PlayerData data = ClientPlayerData.get();
        Font font = mc.font;
        int color = RaceColors.of(data.race());
        int center = width / 2;

        hotbar(g, mc, player, center, height, color, partialTick);
        experience(g, font, data, player, center, height);
        skills(g, font, data, player, center, height, color);

        if (forge.shouldDrawSurvivalElements()) {
            float max = player.getMaxHealth();
            float health = player.getHealth() + player.getAbsorptionAmount();
            String liquid = player.hasEffect(MobEffects.WITHER) || player.hasEffect(MobEffects.POISON)
                    ? "orb_poison" : "orb_health";
            orb(g, font, center - 91 - ORB - 8, height - ORB - 3, player.getHealth() / max, liquid,
                    String.valueOf((int) Math.ceil(health)));
            orb(g, font, center + 91 + 8, height - ORB - 3, data.mana() / data.maxMana(), "orb_mana",
                    String.valueOf((int) data.mana()));

            // Hambre y armadura, discretas sobre cada orbe.
            Ui.bar(g, center - 91 - ORB - 8, height - ORB - 10, ORB, 5,
                    player.getFoodData().getFoodLevel() / 20f, 0xFFD9902F);
            if (player.getArmorValue() > 0) {
                g.drawCenteredString(font, Component.translatable("hud.eternia.armor", player.getArmorValue()),
                        center - 91 - ORB / 2 - 8, height - ORB - 21, 0xFFC8D0E0);
            }
            if (data.maxStamina() > 0) {
                Ui.bar(g, center + 91 + 8, height - ORB - 10, ORB, 5,
                        data.stamina / (float) data.maxStamina(), 0xFFBDF3FF);
            }
        }

        quest(g, font, data, width, player);
        target(g, font, mc, center);
        banners(g, font, data, width, height);
        // Las burbujas de aire y la vida de monturas quedan por encima.
        forge.leftHeight = Math.max(forge.leftHeight, 66);
        forge.rightHeight = Math.max(forge.rightHeight, 66);
    }

    private static void orb(GuiGraphics g, Font font, int x, int y, float ratio, String liquid, String text) {
        g.blit(gui("orb_back"), x, y, 0, 0, ORB, ORB, ORB, ORB);
        int fill = Math.round(ORB * Math.max(0, Math.min(1, ratio)));
        if (fill > 0) g.blit(gui(liquid), x, y + ORB - fill, 0, ORB - fill, ORB, fill, ORB, ORB);
        g.blit(gui("orb_frame"), x, y, 0, 0, ORB, ORB, ORB, ORB);
        g.drawCenteredString(font, text, x + ORB / 2, y + ORB / 2 - 4, 0xFFFFFFFF);
    }

    private static void hotbar(GuiGraphics g, Minecraft mc, Player player, int center, int height,
                               int color, float partialTick) {
        int left = center - 91;
        int y = height - 22;
        Ui.frame(g, left - 2, y - 2, 186, 24, color);
        for (int i = 0; i < 9; i++) {
            int x = left + 1 + i * 20;
            boolean selected = player.getInventory().selected == i;
            g.fill(x + 1, y + 1, x + 19, y + 19, selected ? 0x70000000 | (color & 0xFFFFFF) : 0x50000000);
            g.renderOutline(x, y, 20, 20, selected ? 0xFFFFE28A : Ui.GOLD_DARK);
            if (selected) Ui.gem(g, x + 10, y - 1, color);
            item(g, mc, player.getInventory().items.get(i), x + 2, y + 2);
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty()) {
            Ui.frame(g, left - 2, height - 68, 22, 22, color);
            item(g, mc, off, left + 1, height - 65);
        }
    }

    private static void item(GuiGraphics g, Minecraft mc, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        g.renderItem(stack, x, y);
        g.renderItemDecorations(mc.font, stack, x, y);
    }

    private static void experience(GuiGraphics g, Font font, PlayerData data, Player player, int center, int height) {
        float ratio = data.level() >= Progression.MAX_LEVEL ? 1f
                : data.xp() / (float) Progression.xpForNextLevel(data.level());
        Ui.bar(g, center - 91, height - 29, 182, 5, ratio, 0xFFB98CFF);
        if (player.experienceLevel > 0) {
            g.drawString(font, String.valueOf(player.experienceLevel), center + 74, height - 37, 0xFF80FF20);
        }
    }

    /** Habilidad racial + los tres hechizos del elemento actual. */
    private static void skills(GuiGraphics g, Font font, PlayerData data, Player player, int center,
                               int height, int color) {
        int y = height - 52;
        int x = center - 46;

        Ui.frame(g, x - 4, y, 22, 22, color);
        if (data.race() != null) {
            g.blit(gui(data.race().id()), x - 1, y + 3, 0, 0, 16, 16, 16, 16);
            if (data.cooldown() > 0) cooldown(g, font, x - 1, y + 3, data.cooldown(), data.race().cooldownSeconds);
        }
        g.drawString(font, Keys.name(Keys.ABILITY), x - 3, y - 8, 0xFFB8B4CC);

        Element element = data.element();
        long now = player.level().getGameTime();
        for (int i = 0; i < 3; i++) {
            int sx = x + 24 + i * 23;
            boolean selected = element != null && data.spell() == i;
            int tint = element == null ? 0x8A8A9A : element.color;
            Ui.frame(g, sx, selected ? y - 3 : y, 22, 22, tint);
            if (element == null) continue;
            int iy = (selected ? y - 3 : y) + 3;
            g.blit(gui("element_" + element.id()), sx + 3, iy, 0, 0, 16, 16, 16, 16);
            g.drawString(font, "I".repeat(i + 1), sx + 12, iy + 9, 0xFFFFFFFF);
            if (data.mastery(element) < Element.REQUIRED_MASTERY[i]) {
                g.fill(sx + 3, iy, sx + 19, iy + 16, 0xD0000000);
                g.drawCenteredString(font, "✖", sx + 11, iy + 4, 0xFF8A8A9A);
            } else {
                long wait = data.spellReady[i] - now;
                if (wait > 0 && wait <= Element.COOLDOWN_SECONDS[i] * 20L) {
                    cooldown(g, font, sx + 3, iy, (int) ((wait + 19) / 20), Element.COOLDOWN_SECONDS[i]);
                }
            }
        }
        if (element != null) {
            g.drawString(font, Keys.name(Keys.SPELL_ONE) + " / " + Keys.name(Keys.SPELL_TWO)
                    + " / " + Keys.name(Keys.SPELL_THREE), x + 96, y + 2, 0xFFFFE28A);
            g.drawString(font, Keys.name(Keys.NEXT_ELEMENT) + " " + Component.translatable("hud.eternia.next_element"),
                    x + 96, y + 12, 0xFFB8B4CC);
        }
    }

    private static void cooldown(GuiGraphics g, Font font, int x, int y, int seconds, int total) {
        int fill = 16 * Math.min(seconds, total) / total;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fill(x, y + 16 - fill, x + 16, y + 16, 0xC0000000);
        g.drawCenteredString(font, String.valueOf(seconds), x + 8, y + 4, 0xFFFFFFFF);
        g.pose().popPose();
    }

    private static void quest(GuiGraphics g, Font font, PlayerData data, int width, Player player) {
        int y = 28;
        Quest legacy = Quest.at(data.quest);
        if (legacy != null) {
            Component name = Component.translatable("quest.eternia." + legacy.id());
            Component goal = Component.translatable("quest.eternia." + legacy.id() + ".desc")
                    .append(" (" + data.questProgress + "/" + legacy.goal + ")");
            int w = Math.max(font.width(name), font.width(goal)) + 14;
            int x = width - w - 4;
            Ui.frame(g, x, y, w, 26, 0xFFFFE28A);
            g.drawString(font, name, x + 7, y + 4, 0xFFFFE28A);
            g.drawString(font, goal, x + 7, y + 15, 0xFFD8D4E8);
            y += 30;
        }

        GuidedMission active = GuidedMission.byId(data.guidedMission);
        if (active != null) {
            Component title = Component.translatable("mission.eternia." + active.id() + ".title");
            Component description = Component.translatable("mission.eternia." + active.id() + ".description");
            Component progress = data.guidedMissionReady
                    ? Component.translatable("mission.eternia.hud_ready")
                    : Component.translatable("mission.eternia.progress",
                            data.guidedMissionProgress, active.goal);
            BlockPos waypoint = data.guidedWaypoint();
            Component destination = waypoint == null ? Component.translatable("mission.eternia.no_destination")
                    : Component.translatable("mission.eternia.destination",
                    relativeDirection(player, waypoint), Math.round(Math.sqrt(
                            Math.pow(waypoint.getX() + 0.5 - player.getX(), 2)
                                    + Math.pow(waypoint.getZ() + 0.5 - player.getZ(), 2))));
            int w = Math.max(Math.max(font.width(title), font.width(description)),
                    Math.max(font.width(progress), font.width(destination))) + 14;
            w = Math.min(w, Math.max(150, width - 8));
            int x = width - w - 4;
            Ui.frame(g, x, y, w, 40, 0xFF9C7CFF);
            g.drawString(font, title, x + 7, y + 3, 0xFFFFE28A);
            g.drawString(font, description, x + 7, y + 13, 0xFFD8D4E8);
            g.drawString(font, progress, x + 7, y + 23, 0xFFFFFFFF);
            g.drawString(font, destination, x + 7, y + 31, 0xFFBDF3FF);
            y += 44;
        }

        if (data.heatExposure() > 0) {
            Component heat = Component.translatable("hud.eternia.heat", data.heatExposure());
            int w = Math.max(90, font.width(heat) + 14);
            int x = width - w - 4;
            Ui.frame(g, x, y, w, 15, 0xFFEA783E);
            g.drawString(font, heat, x + 6, y + 3, 0xFFFFD9A0);
            Ui.bar(g, x + 6, y + 11, w - 12, 2, data.heatExposure() / 100f, 0xFFEF7538);
            y += 18;
        }
        if (data.coldExposure() > 0) {
            Component cold = Component.translatable("hud.eternia.cold", data.coldExposure());
            int w = Math.max(90, font.width(cold) + 14);
            int x = width - w - 4;
            Ui.frame(g, x, y, w, 15, 0xFF51BFEA);
            g.drawString(font, cold, x + 6, y + 3, 0xFFC8F3FF);
            Ui.bar(g, x + 6, y + 11, w - 12, 2, data.coldExposure() / 100f, 0xFF51BFEA);
        }
    }

    private static String relativeDirection(Player player, BlockPos waypoint) {
        double dx = waypoint.getX() + 0.5 - player.getX();
        double dz = waypoint.getZ() + 0.5 - player.getZ();
        float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        float relative = net.minecraft.util.Mth.wrapDegrees(targetYaw - player.getYRot());
        if (relative >= -22.5f && relative < 22.5f) return "↑";
        if (relative >= 22.5f && relative < 67.5f) return "↗";
        if (relative >= 67.5f && relative < 112.5f) return "→";
        if (relative >= 112.5f && relative < 157.5f) return "↘";
        if (relative >= 157.5f || relative < -157.5f) return "↓";
        if (relative >= -157.5f && relative < -112.5f) return "↙";
        if (relative >= -112.5f && relative < -67.5f) return "←";
        return "↖";
    }

    /** Ficha del enemigo al que se apunta. */
    private static void target(GuiGraphics g, Font font, Minecraft mc, int center) {
        if (!(mc.crosshairPickEntity instanceof LivingEntity entity) || !entity.isAlive()) return;
        Ui.frame(g, center - 70, 16, 140, 26, 0xFFC9303E);
        g.drawCenteredString(font, entity.getDisplayName(), center, 20, 0xFFFFFFFF);
        Ui.bar(g, center - 60, 31, 120, 7, entity.getHealth() / entity.getMaxHealth(), 0xFFC9303E);
    }

    /** Anuncios grandes: subida de nivel y cambio de hechizo. */
    private static void banners(GuiGraphics g, Font font, PlayerData data, int width, int height) {
        long time = System.currentTimeMillis();
        if (lastLevel >= 0 && data.level() > lastLevel) levelUpAt = time;
        lastLevel = data.level();
        if (data.element() != lastElement || data.spell() != lastSpell) {
            lastElement = data.element();
            lastSpell = data.spell();
            switchedAt = time;
        }

        if (time - levelUpAt < 2500) {
            float grow = Math.min(1f, (time - levelUpAt) / 250f);
            g.pose().pushPose();
            g.pose().translate(width / 2f, height / 3f, 0);
            g.pose().scale(1 + 1.5f * grow, 1 + 1.5f * grow, 1);
            g.drawCenteredString(font, Component.translatable("hud.eternia.level_up", data.level()), 0, -4, 0xFFFFE28A);
            g.pose().popPose();
        }
        if (lastElement != null && time - switchedAt < 1500) {
            Component name = Component.translatable("spell.eternia." + lastElement.id() + "." + (lastSpell + 1));
            int w = font.width(name) + 34;
            int x = (width - w) / 2;
            Ui.frame(g, x, height - 90, w, 20, lastElement.color);
            g.blit(gui("element_" + lastElement.id()), x + 6, height - 88, 0, 0, 16, 16, 16, 16);
            g.drawString(font, name, x + 26, height - 84, 0xFF000000 | lastElement.color);
        }
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "rpg_hud", Hud::render);
        }
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class HideVanilla {
        @SubscribeEvent
        public static void pre(RenderGuiOverlayEvent.Pre event) {
            Player player = Minecraft.getInstance().player;
            if (player == null || player.isSpectator()) return;
            ResourceLocation id = event.getOverlay().id();
            if (id.equals(VanillaGuiOverlay.PLAYER_HEALTH.id()) || id.equals(VanillaGuiOverlay.ARMOR_LEVEL.id())
                    || id.equals(VanillaGuiOverlay.FOOD_LEVEL.id()) || id.equals(VanillaGuiOverlay.EXPERIENCE_BAR.id())
                    || id.equals(VanillaGuiOverlay.HOTBAR.id())) {
                event.setCanceled(true);
            }
        }
    }

    private Hud() {}
}
