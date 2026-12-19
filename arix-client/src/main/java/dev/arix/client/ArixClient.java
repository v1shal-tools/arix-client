package dev.arix.client;

import dev.arix.client.config.ConfigManager;
import dev.arix.client.gui.ClickGuiScreen;
import dev.arix.client.hud.HudModule;
import dev.arix.client.module.Module;
import dev.arix.client.module.ModuleManager;
import dev.arix.client.util.Input;
import dev.arix.client.util.PortBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ArixClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("ArixClient");
    // Version-sensitive: KeyBinding.Category exists on 1.21.9+. On older versions pass a String category instead.
    public static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("arix", "client"));

    private static KeyBinding guiKey;
    private static int tickCounter;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.arix.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ModuleManager.init();
        ConfigManager.load();
        PortBridge.saveIfChanged();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) mc.setScreen(new ClickGuiScreen());
            for (Module m : ModuleManager.all()) if (m.isEnabled()) m.onTick();
            if (++tickCounter % 10 == 0) PortBridge.saveIfChanged();
        });

        // Version-sensitive: HudRenderCallback is deprecated on newer Fabric API in favour of HudElementRegistry.
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            if (mc.currentScreen == null) Input.poll();
            for (HudModule h : ModuleManager.enabledHuds()) h.render(ctx);
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> ConfigManager.save());
        LOG.info("Arix Client loaded with {} modules", ModuleManager.all().size());
    }
}
