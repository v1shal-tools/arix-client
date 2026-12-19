package dev.arix.client.hud;

import dev.arix.client.gui.Theme;
import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;

public abstract class HudModule extends Module {
    public int x = 4, y = 4, w = 60, h = 12;
    protected final BoolSetting background = add(new BoolSetting("Background", true));

    protected HudModule(String name, String desc) { this(name, desc, Category.HUD); }
    protected HudModule(String name, String desc, Category c) { super(name, desc, c); }

    /** Draw at (x, y) and keep w / h up to date (used by the HUD editor). */
    public abstract void render(DrawContext ctx);

    protected void panel(DrawContext ctx, int width, int height) {
        w = width; h = height;
        if (background.get()) {
            ctx.fill(x, y, x + w, y + h, Theme.HUD_BG);
            ctx.fill(x, y, x + 2, y + h, Theme.ACCENT);
        }
    }
}
