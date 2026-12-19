package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.BoolSetting;

/** PolyWeather-style: hide rain and thunder on your client only. */
public class WeatherControl extends Module {
    private final BoolSetting rain = add(new BoolSetting("Clear Rain", true));
    private final BoolSetting thunder = add(new BoolSetting("Clear Thunder", true));

    public WeatherControl() { super("Weather", "Hides rain and thunder (client-side only)", Category.VISUAL); }

    @Override public void onTick() {
        if (mc.world == null) return;
        if (rain.get()) mc.world.setRainGradient(0f);
        if (thunder.get()) mc.world.setThunderGradient(0f);
    }
}
