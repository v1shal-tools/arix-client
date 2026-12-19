package dev.arix.client.gui;

import dev.arix.client.config.ConfigManager;
import dev.arix.client.hud.HudModule;
import dev.arix.client.module.ModuleManager;
import dev.arix.client.util.Input;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

import static dev.arix.client.gui.Theme.hit;

/** Drag enabled HUD elements anywhere on screen. ESC saves and closes. */
public class HudEditorScreen extends Screen {
    private HudModule dragging;
    private int offX, offY;

    public HudEditorScreen() { super(Text.literal("Arix HUD Editor")); }

    @Override public boolean shouldPause() { return false; }

    @Override public void close() { ConfigManager.save(); super.close(); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        Input.poll();
        ctx.fill(0, 0, width, height, 0x30000000);
        String hint = "Drag HUD elements  |  ESC to save & close";
        ctx.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, 6, Theme.ACCENT, true);

        List<HudModule> huds = ModuleManager.enabledHuds();
        if (Input.pressed(0)) {
            for (int i = huds.size() - 1; i >= 0; i--) {
                HudModule hm = huds.get(i);
                if (hit(mx, my, hm.x, hm.y, hm.w, hm.h)) { dragging = hm; offX = mx - hm.x; offY = my - hm.y; break; }
            }
        }
        if (dragging != null) {
            if (Input.down(0)) {
                dragging.x = Math.max(0, Math.min(width - dragging.w, mx - offX));
                dragging.y = Math.max(0, Math.min(height - dragging.h, my - offY));
            } else dragging = null;
        }
        for (HudModule hm : huds)
            Theme.outline(ctx, hm.x - 1, hm.y - 1, hm.w + 2, hm.h + 2, hm == dragging ? Theme.ACCENT : Theme.ACCENT2);
    }
}
