package dev.arix.client.module.impl;

import dev.arix.client.ArixClient;
import dev.arix.client.module.Category;
import dev.arix.client.module.Module;
import dev.arix.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Zoom extends Module {
    private final NumberSetting zoomFov = add(new NumberSetting("Zoom FOV", 30, 30, 70, 5));
    private final KeyBinding key;
    private boolean zooming;
    private int saved;

    public Zoom() {
        super("Zoom", "Hold the zoom key (default C) to zoom in", Category.VISUAL);
        key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arix.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, ArixClient.CATEGORY));
    }

    @Override public void onTick() {
        var opt = mc.options.getFov();
        if (key.isPressed()) {
            if (!zooming) { saved = opt.getValue(); zooming = true; }
            opt.setValue(zoomFov.intValue());
        } else if (zooming) {
            opt.setValue(saved); zooming = false;
        }
    }

    @Override public void onDisable() {
        if (zooming) { mc.options.getFov().setValue(saved); zooming = false; }
    }
}
