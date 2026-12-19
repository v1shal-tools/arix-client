
package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.NumberSetting;

public class TimeChanger extends Module {

    private final NumberSetting time =
            add(new NumberSetting("Time", 6000, 0, 23999, 500));

    public TimeChanger() {
        super(
            "Time Changer",
            "Changes the client-side time of day",
            Category.VISUAL
        );
    }

    @Override
    public void onTick() {
        if (mc.world == null) {
            return;
        }

        long selectedTime = time.get().longValue();

        mc.world.getLevelProperties().setTimeOfDay(selectedTime);
    }
}
