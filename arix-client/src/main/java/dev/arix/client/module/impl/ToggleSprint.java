package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;

public class ToggleSprint extends Module {
    public ToggleSprint() { super("Toggle Sprint", "Sprint automatically while moving forward", Category.UTILITY); }

    @Override public void onTick() {
        if (mc.player != null && mc.currentScreen == null && mc.options.forwardKey.isPressed())
            mc.options.sprintKey.setPressed(true);
    }

    @Override public void onDisable() { mc.options.sprintKey.setPressed(false); }
}
