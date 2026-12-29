package com.eternia.legends.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Boton con estilo propio en lugar del gris de Minecraft. */
public class EterniaButton extends Button {
    public EterniaButton(int x, int y, int w, int h, Component label, OnPress action) {
        super(x, y, w, h, label, action, DEFAULT_NARRATION);
    }

    @Override
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean hover = active && isHoveredOrFocused();
        int x = getX();
        int y = getY();
        g.fillGradient(x, y, x + width, y + height,
                hover ? 0xFF4A356E : active ? 0xFF2A1F40 : 0xFF17131F,
                hover ? 0xFF2A1C48 : active ? 0xFF150F24 : 0xFF100D16);
        g.renderOutline(x, y, width, height, hover ? 0xFFFFE28A : active ? Ui.GOLD : 0xFF4A4256);
        if (hover) {
            Ui.gem(g, x + 1, y + height / 2, 0x6FD6F0);
            Ui.gem(g, x + width - 2, y + height / 2, 0x6FD6F0);
        }
        renderString(g, Minecraft.getInstance().font, hover ? 0xFFFFE28A : active ? 0xFFEDE6FF : 0xFF6E687C);
    }
}
