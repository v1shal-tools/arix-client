package dev.arix.ports.render;

import dev.arix.ports.PortConfig;
import net.minecraft.client.gui.GuiGraphics;

/** Draws a configurable cross / dot crosshair with plain rectangles. Returns true when it drew one. */
public final class CrosshairRenderer {
    private CrosshairRenderer() {}

    public static boolean render(GuiGraphics g) {
        PortConfig.refresh();
        if (!PortConfig.crosshairEnabled) return false;

        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int size = PortConfig.crosshairSize, gap = PortConfig.crosshairGap, t = PortConfig.crosshairThickness;
        int lo = t / 2, hi = t - lo;

        int[][] rects = new int[5][];
        rects[0] = new int[]{cx - lo - gap - size, cy - lo, cx - lo - gap, cy + hi};      // left
        rects[1] = new int[]{cx + hi + gap, cy - lo, cx + hi + gap + size, cy + hi};      // right
        rects[2] = new int[]{cx - lo, cy - lo - gap - size, cx + hi, cy - lo - gap};      // up
        rects[3] = new int[]{cx - lo, cy + hi + gap, cx + hi, cy + hi + gap + size};      // down
        rects[4] = PortConfig.crosshairDot ? new int[]{cx - lo, cy - lo, cx + hi, cy + hi} : null;

        if (PortConfig.crosshairOutline)
            for (int[] r : rects) if (r != null) g.fill(r[0] - 1, r[1] - 1, r[2] + 1, r[3] + 1, 0xFF000000);
        for (int[] r : rects) if (r != null) g.fill(r[0], r[1], r[2], r[3], PortConfig.crosshairColor);
        return true;
    }
}
