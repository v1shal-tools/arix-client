package dev.arix.client.hud;

import dev.arix.client.gui.Theme;
import dev.arix.client.module.Category;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Supplier;

/** Generic text element: one or more lines produced by a supplier. */
public class TextHud extends HudModule {
    private final Supplier<String> text;

    public TextHud(String name, String desc, Supplier<String> text) { this(name, desc, Category.HUD, text); }

    public TextHud(String name, String desc, Category c, Supplier<String> text) {
        super(name, desc, c);
        this.text = text;
    }

    @Override public void render(DrawContext ctx) {
        String s = text.get();
        if (s == null) s = "";
        String[] lines = s.split("\n");
        TextRenderer tr = mc.textRenderer;
        int mw = 0;
        for (String l : lines) mw = Math.max(mw, tr.getWidth(l));
        panel(ctx, mw + 9, lines.length * 10 + 4);
        for (int i = 0; i < lines.length; i++)
            ctx.drawText(tr, lines[i], x + 5, y + 3 + i * 10, Theme.TEXT, true);
    }
}
