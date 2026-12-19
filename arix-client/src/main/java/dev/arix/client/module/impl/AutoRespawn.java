package dev.arix.client.module.impl;

import dev.arix.client.module.Category;
import dev.arix.client.module.Module;

public class AutoRespawn extends Module {
    public AutoRespawn() { super("Auto Respawn", "Respawns instantly after you die", Category.UTILITY); }

    @Override public void onTick() {
        if (mc.player != null && mc.player.isDead()) mc.player.requestRespawn();
    }
}
