package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.NumberSetting;

/** Drops the frame cap while the window is not focused, restores it when you come back. */
public class DynamicFps extends Module {
    private final NumberSetting unfocused = add(new NumberSetting("Unfocused FPS", 15, 10, 60, 5));
    private int saved = -1;

    public DynamicFps() { super("Dynamic FPS", "Lowers FPS while the game is in the background", Category.UTILITY); }

    @Override public void onTick() {
        var opt = mc.options.getMaxFps();
        if (!mc.isWindowFocused()) {
            if (saved < 0) saved = opt.getValue();
            opt.setValue(unfocused.intValue());
        } else restore();
    }

    @Override public void onDisable() { restore(); }

    private void restore() {
        if (saved >= 0) { mc.options.getMaxFps().setValue(saved); saved = -1; }
    }
}
