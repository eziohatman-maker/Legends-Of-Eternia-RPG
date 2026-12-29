package com.eternia.legends.client;

import net.minecraft.client.gui.GuiGraphics;

/** Marcos y adornos propios de Eternia. */
public final class Ui {
    public static final int GOLD = 0xFFC9A55C;
    public static final int GOLD_DARK = 0xFF6E5428;

    public static void frame(GuiGraphics g, int x, int y, int w, int h, int accent) {
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xE80D0A16);
        g.fillGradient(x + 2, y + 2, x + w - 2, y + h - 2, 0x50000000 | (accent & 0xFFFFFF), 0x00000000);
        g.renderOutline(x, y, w, h, GOLD_DARK);
        g.renderOutline(x + 1, y + 1, w - 2, h - 2, GOLD);
        gem(g, x + 1, y + 1, accent);
        gem(g, x + w - 2, y + 1, accent);
        gem(g, x + 1, y + h - 2, accent);
        gem(g, x + w - 2, y + h - 2, accent);
    }

    /** Rombo de 5x5 centrado en (x, y). */
    public static void gem(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y - 2, x + 1, y + 3, GOLD);
        g.fill(x - 1, y - 1, x + 2, y + 2, GOLD);
        g.fill(x - 2, y, x + 3, y + 1, GOLD);
        g.fill(x, y - 1, x + 1, y + 2, color | 0xFF000000);
        g.fill(x - 1, y, x + 2, y + 1, color | 0xFF000000);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float ratio, int color) {
        int fill = (int) ((w - 2) * Math.max(0, Math.min(1, ratio)));
        g.fill(x, y, x + w, y + h, GOLD_DARK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF0D0A16);
        g.fill(x + 1, y + 1, x + 1 + fill, y + h - 1, color);
        g.fill(x + 1, y + 1, x + 1 + fill, y + 2, 0x60FFFFFF);
    }

    private Ui() {}
}
