package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.Setting;

/**
 * A module whose real work is done by the separate arix-ports mod (Mojang-mapped mixins adapted from Polyfrost).
 * Its state and settings are written to config/arix-ports.json by PortBridge.
 */
public class PortModule extends Module {
    public final String key;

    public PortModule(String name, String description, Category category, String key) {
        super(name, description, category);
        this.key = key;
    }

    public PortModule with(Setting<?> setting) { add(setting); return this; }
}
