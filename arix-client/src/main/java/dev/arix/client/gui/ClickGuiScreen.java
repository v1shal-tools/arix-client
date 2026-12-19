package dev.arix.client.gui;

import dev.arix.client.config.ConfigManager;
import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.module.ModuleManager;
import dev.arix.client.setting.BoolSetting;
import dev.arix.client.setting.NumberSetting;
import dev.arix.client.setting.Setting;
import dev.arix.client.util.BundledMods;
import dev.arix.client.util.Input;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Locale;

import static dev.arix.client.gui.Theme.hit;

public class ClickGuiScreen extends Screen {
    private static final int W = 470, H = 250, CARD_W = 106, CARD_H = 20;
    private static Category category = Category.HUD;
    private static Module selected;
    private NumberSetting activeSlider;

    public ClickGuiScreen() { super(Text.literal("Arix Client")); }

    @Override public boolean shouldPause() { return false; }

    @Override public void close() { ConfigManager.save(); super.close(); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Input.poll();
        boolean lc = Input.pressed(0), rc = Input.pressed(1);
        int x0 = (width - W) / 2, y0 = (height - H) / 2;

        ctx.fill(0, 0, width, height, 0x70000000);
        Theme.outline(ctx, x0 - 1, y0 - 1, W + 2, H + 2, Theme.ACCENT);
        ctx.fill(x0, y0, x0 + W, y0 + H, Theme.BG);
        ctx.fill(x0, y0, x0 + W, y0 + 24, Theme.HEADER);
        ctx.fill(x0, y0 + 24, x0 + W, y0 + 25, Theme.ACCENT);
        ctx.drawText(textRenderer, "Arix Client", x0 + 8, y0 + 8, Theme.ACCENT, true);
        ctx.drawText(textRenderer, "open source ~ ^_^", x0 + 16 + textRenderer.getWidth("Arix Client"), y0 + 8, Theme.MUTED, true);

        // ---- sidebar ----
        ctx.fill(x0, y0 + 25, x0 + 90, y0 + H, Theme.PANEL);
        int ty = y0 + 32;
        for (Category c : Category.values()) {
            boolean hov = hit(mx, my, x0 + 4, ty, 82, 20), sel = c == category;
            ctx.fill(x0 + 4, ty, x0 + 86, ty + 20, sel ? Theme.CARD_ON : hov ? Theme.CARD_HOVER : Theme.CARD_OFF);
            if (sel) ctx.fill(x0 + 4, ty, x0 + 6, ty + 20, Theme.ACCENT);
            ctx.drawText(textRenderer, c.label, x0 + 12, ty + 6, Theme.TEXT, true);
            if (lc && hov) { category = c; selected = null; }
            ty += 24;
        }
        int by = y0 + H - 26;
        boolean hovEdit = hit(mx, my, x0 + 4, by, 82, 20);
        ctx.fill(x0 + 4, by, x0 + 86, by + 20, hovEdit ? Theme.ACCENT2 : Theme.CARD_OFF);
        ctx.drawText(textRenderer, "Edit HUD", x0 + 12, by + 6, Theme.TEXT, true);
        if (lc && hovEdit) { client.setScreen(new HudEditorScreen()); return; }

        if (category == Category.OPTIMIZATION) { renderOptimization(ctx, mx, my, x0, y0); return; }

        // ---- module cards ----
        List<Module> mods = ModuleManager.byCategory(category);
        int sx = x0 + 96, sy = y0 + 32;
        Module hovered = null;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int cx = sx + (i % 2) * (CARD_W + 4), cy = sy + (i / 2) * (CARD_H + 4);
            boolean hov = hit(mx, my, cx, cy, CARD_W, CARD_H);
            if (hov) hovered = m;
            ctx.fill(cx, cy, cx + CARD_W, cy + CARD_H, m.isEnabled() ? Theme.CARD_ON : hov ? Theme.CARD_HOVER : Theme.CARD_OFF);
            if (m == selected) Theme.outline(ctx, cx, cy, CARD_W, CARD_H, Theme.ACCENT2);
            ctx.drawText(textRenderer, m.name, cx + 6, cy + 6, Theme.TEXT, true);
            ctx.fill(cx + CARD_W - 8, cy + 7, cx + CARD_W - 3, cy + 12, m.isEnabled() ? Theme.ACCENT : 0xFF1A1326);
            if (hov && lc) m.toggle();
            if (hov && rc) selected = m;
        }

        // ---- settings panel ----
        int px = x0 + 322, py = y0 + 32, pw = 140;
        ctx.fill(px, py, px + pw, y0 + H - 8, Theme.PANEL);
        if (selected == null) {
            ctx.drawText(textRenderer, "Right-click a module", px + 6, py + 8, Theme.MUTED, true);
            ctx.drawText(textRenderer, "to edit its settings", px + 6, py + 20, Theme.MUTED, true);
        } else {
            ctx.drawText(textRenderer, selected.name, px + 6, py + 6, Theme.ACCENT, true);
            int dy = py + 20;
            for (var line : textRenderer.wrapLines(Text.literal(selected.description), pw - 12)) {
                ctx.drawText(textRenderer, line, px + 6, dy, Theme.MUTED, true);
                dy += 10;
            }
            dy += 6;
            for (Setting<?> st : selected.settings) {
                if (st instanceof BoolSetting b) {
                    boolean hov = hit(mx, my, px + 4, dy, pw - 8, 16);
                    ctx.fill(px + 4, dy, px + pw - 4, dy + 16, hov ? Theme.CARD_HOVER : Theme.CARD_OFF);
                    ctx.drawText(textRenderer, b.name, px + 8, dy + 4, Theme.TEXT, true);
                    ctx.fill(px + pw - 16, dy + 4, px + pw - 8, dy + 12, b.get() ? Theme.ACCENT : 0xFF1A1326);
                    if (hov && lc) b.toggle();
                    dy += 20;
                } else if (st instanceof NumberSetting n) {
                    ctx.drawText(textRenderer, String.format(Locale.ROOT, "%s: %.1f", n.name, n.get()), px + 6, dy, Theme.TEXT, true);
                    int tx = px + 6, tw = pw - 12, tyy = dy + 12;
                    ctx.fill(tx, tyy, tx + tw, tyy + 6, Theme.CARD_OFF);
                    double ratio = (n.get() - n.min) / (n.max - n.min);
                    ctx.fill(tx, tyy, tx + (int) (tw * ratio), tyy + 6, Theme.ACCENT);
                    if (lc && hit(mx, my, tx, tyy - 2, tw, 10)) activeSlider = n;
                    if (activeSlider == n && Input.down(0)) {
                        double r = Math.max(0, Math.min(1, (mx - tx) / (double) tw));
                        n.set(n.min + r * (n.max - n.min));
                    }
                    dy += 26;
                }
            }
        }
        if (!Input.down(0)) activeSlider = null;

        // ---- footer ----
        String foot = hovered != null ? hovered.description : "LMB toggle  |  RMB settings  |  ESC close";
        ctx.drawText(textRenderer, foot, x0 + 96, y0 + H - 14, Theme.MUTED, true);
    }

    private void renderOptimization(DrawContext ctx, int mx, int my, int x0, int y0) {
        var list = BundledMods.LIST;
        int sx = x0 + 96, sy = y0 + 32, installed = 0;
        String hovered = null;
        for (int i = 0; i < list.size(); i++) {
            var b = list.get(i);
            boolean on = b.installed();
            if (on) installed++;
            int cx = sx + (i % 2) * (CARD_W + 4), cy = sy + (i / 2) * (CARD_H + 4);
            boolean hov = hit(mx, my, cx, cy, CARD_W, CARD_H);
            if (hov) hovered = b.description();
            ctx.fill(cx, cy, cx + CARD_W, cy + CARD_H, hov ? Theme.CARD_HOVER : Theme.CARD_OFF);
            ctx.drawText(textRenderer, b.name(), cx + 6, cy + 6, Theme.TEXT, true);
            ctx.fill(cx + CARD_W - 8, cy + 7, cx + CARD_W - 3, cy + 12, on ? 0xFF55FF88 : 0xFFFF5555);
        }
        int px = x0 + 322, py = y0 + 32, pw = 140;
        ctx.fill(px, py, px + pw, y0 + H - 8, Theme.PANEL);
        ctx.drawText(textRenderer, "Bundled mods", px + 6, py + 6, Theme.ACCENT, true);
        ctx.drawText(textRenderer, installed + "/" + list.size() + " loaded", px + 6, py + 20, Theme.TEXT, true);
        int dy = py + 38;
        String help = "Green = loaded, red = missing. Run tools/install-mods.ps1 to download the missing ones, then restart the game.";
        for (var line : textRenderer.wrapLines(Text.literal(help), pw - 12)) {
            ctx.drawText(textRenderer, line, px + 6, dy, Theme.MUTED, true);
            dy += 10;
        }
        ctx.drawText(textRenderer, hovered != null ? hovered : "Real mods shipped with Arix Client", x0 + 96, y0 + H - 14, Theme.MUTED, true);
    }
}
