package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.NumberSetting;

/**
 * PolyTime-style: lock the time of day on your client only.
 * Version-sensitive: 1.21.11 reworked world time. If setTimeOfDay does not compile, delete this
 * class and its registration line in ModuleManager.
 */
public class TimeChanger extends Module {
    private final NumberSetting time = add(new NumberSetting("Time", 6000, 0, 24000, 500));

    public TimeChanger() { super("Time Changer", "Locks the time of day (0 = sunrise, 6000 = noon, 18000 = midnight)", Category.VISUAL); }

    @Override public void onTick() {
        if (mc.world != null) mc.world.setTimeOfDay((long) time.get().doubleValue());
    }
}
