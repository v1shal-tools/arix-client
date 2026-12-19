package dev.arix.client.hud;

import dev.arix.client.gui.Theme;
import dev.arix.client.util.Input;
import net.minecraft.client.gui.DrawContext;

public class Keystrokes extends HudModule {
    private static final int S = 18, G = 2;

    public Keystrokes() { super("Keystrokes", "WASD, mouse buttons and jump with CPS"); }

    @Override public void render(DrawContext ctx) {
        var o = mc.options;
        int full = 3 * S + 2 * G;
        w = full; h = 3 * (S + G) + 10;
        key(ctx, x + S + G, y, S, S, "W", o.forwardKey.isPressed());
        key(ctx, x, y + S + G, S, S, "A", o.leftKey.isPressed());
        key(ctx, x + S + G, y + S + G, S, S, "S", o.backKey.isPressed());
        key(ctx, x + 2 * (S + G), y + S + G, S, S, "D", o.rightKey.isPressed());
        int half = (full - G) / 2;
        key(ctx, x, y + 2 * (S + G), half, S, "L " + Input.cps(0), Input.down(0));
        key(ctx, x + half + G, y + 2 * (S + G), full - half - G, S, "R " + Input.cps(1), Input.down(1));
        key(ctx, x, y + 3 * (S + G), full, 10, "-", o.jumpKey.isPressed());
    }

    private void key(DrawContext ctx, int bx, int by, int bw, int bh, String label, boolean on) {
        ctx.fill(bx, by, bx + bw, by + bh, on ? Theme.KEY_ON : Theme.HUD_BG);
        var tr = mc.textRenderer;
        ctx.drawText(tr, label, bx + (bw - tr.getWidth(label)) / 2, by + (bh - 8) / 2, Theme.TEXT, true);
    }
}
