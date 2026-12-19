package dev.arix.client.hud;

import dev.arix.client.gui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.ArrayList;
import java.util.List;

public class PotionHud extends HudModule {
    public PotionHud() { super("Potions", "Active status effects and time left"); }

    @Override public void render(DrawContext ctx) {
        List<String> lines = new ArrayList<>();
        if (mc.player != null) {
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                lines.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                        + "  " + (sec / 60) + ":" + String.format("%02d", sec % 60));
            }
        }
        if (lines.isEmpty()) lines.add("No effects");
        int mw = 0;
        for (String l : lines) mw = Math.max(mw, mc.textRenderer.getWidth(l));
        panel(ctx, mw + 9, lines.size() * 10 + 4);
        for (int i = 0; i < lines.size(); i++)
            ctx.drawText(mc.textRenderer, lines.get(i), x + 5, y + 3 + i * 10, Theme.TEXT, true);
    }
}
