package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.player.PlayerData;
import com.eternia.legends.player.Progression;
import com.eternia.legends.player.Stat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Boton "Eternia" en el inventario, para abrir el menu sin teclado. */
@Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MenuAccess {

    @SubscribeEvent
    public static void addButton(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            event.addListener(new EterniaButton(panelX(event.getScreen()), event.getScreen().height / 2 + 62, 100, 20,
                    Component.literal("✦ Eternia ✦"), b -> Minecraft.getInstance().setScreen(new EterniaScreen())));
        }
    }

    private static int panelX(Screen screen) {
        int inventoryLeft = screen instanceof AbstractContainerScreen<?> c ? c.getGuiLeft() : screen.width / 2 - 88;
        return Math.max(2, inventoryLeft - 104);
    }

    /** Ficha del personaje junto al inventario. */
    @SubscribeEvent
    public static void panel(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        PlayerData data = ClientPlayerData.get();
        GuiGraphics g = event.getGuiGraphics();
        int x = panelX(screen);
        int y = screen.height / 2 - 83;
        int color = RaceColors.of(data.race());
        Ui.frame(g, x, y, 100, 142, color);
        if (data.race() != null) {
            g.blit(new ResourceLocation(Eternia.MODID, "textures/gui/" + data.race().id() + ".png"),
                    x + 42, y + 5, 0, 0, 16, 16, 16, 16);
            g.drawCenteredString(mc.font, Component.translatable("race.eternia." + data.race().id()), x + 50, y + 24, color);
        }
        g.drawCenteredString(mc.font, data.lineage() == null ? Component.translatable("message.eternia.none")
                : Component.translatable("lineage.eternia." + data.lineage().id()), x + 50, y + 36, 0xFFB98CFF);
        g.drawString(mc.font, Component.translatable("hud.eternia.level", data.level()), x + 6, y + 50, 0xFFFFE28A);
        float xp = data.xp() / (float) Progression.xpForNextLevel(data.level());
        g.fill(x + 6, y + 61, x + 94, y + 64, 0xFF000000);
        g.fill(x + 6, y + 61, x + 6 + (int) (88 * Math.min(1, xp)), y + 64, 0xFFB98CFF);
        g.drawString(mc.font, (int) Math.ceil(mc.player.getHealth()) + "/" + (int) mc.player.getMaxHealth() + " HP",
                x + 6, y + 68, 0xFFFF8A8A);
        g.drawString(mc.font, (int) data.mana() + "/" + data.maxMana() + " MP", x + 6, y + 79, 0xFF8AC0FF);
        for (Stat stat : Stat.values()) {
            g.drawString(mc.font, Component.translatable("stat.eternia." + stat.id()).append(": " + data.stat(stat)),
                    x + 6, y + 94 + stat.ordinal() * 11, 0xFFFFFFFF);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientLooks.clear();
    }

    private MenuAccess() {}
}
