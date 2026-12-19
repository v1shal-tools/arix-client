package dev.arix.client.gui;

import net.minecraft.client.gui.DrawContext;

public final class Theme {
    public static final int BG = 0xF01A1326, HEADER = 0xFF2A1D42, PANEL = 0xFF231A38;
    public static final int CARD_OFF = 0xFF33284D, CARD_HOVER = 0xFF3F3260, CARD_ON = 0xFF7A3E9D;
    public static final int ACCENT = 0xFFFF7EB6, ACCENT2 = 0xFFB48CFF;
    public static final int TEXT = 0xFFFFFFFF, MUTED = 0xFFB9A9D6;
    public static final int HUD_BG = 0x90140E22, KEY_ON = 0xB0FF7EB6;

    private Theme() {}

    public static void outline(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x, y, x + w, y + 1, col);
        c.fill(x, y + h - 1, x + w, y + h, col);
        c.fill(x, y, x + 1, y + h, col);
        c.fill(x + w - 1, y, x + w, y + h, col);
    }

    public static boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
