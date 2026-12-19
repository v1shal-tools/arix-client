package dev.arix.client.module;

import dev.arix.client.hud.*;
import dev.arix.client.module.impl.*;
import dev.arix.client.setting.BoolSetting;
import dev.arix.client.setting.NumberSetting;
import dev.arix.client.util.Input;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ModuleManager {
    private static final List<Module> ALL = new ArrayList<>();
    private static int hudIndex = 0;
    private static double lx, lz, speed;
    private static long lt;
    private static double lastReach;

    private ModuleManager() {}

    public static void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        DateTimeFormatter clock = DateTimeFormatter.ofPattern("HH:mm:ss");

        // ---- HUD ----
        add(new TextHud("FPS", "Frames per second", () -> mc.getCurrentFps() + " FPS"), true);
        add(new TextHud("CPS", "Clicks per second (left | right)",
                () -> Input.cps(0) + " | " + Input.cps(1) + " CPS"), true);
        add(new TextHud("Coordinates", "Your XYZ position", () -> mc.player == null ? "" :
                String.format(Locale.ROOT, "XYZ %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())), true);
        add(new TextHud("Ping", "Latency to the server", () -> {
            if (mc.player == null || mc.getNetworkHandler() == null) return "-- ms";
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return (e == null ? 0 : e.getLatency()) + " ms";
        }), false);
        add(new TextHud("Clock", "Your local time", () -> LocalTime.now().format(clock)), false);
        add(new TextHud("Direction", "Facing direction", () -> {
            if (mc.player == null) return "";
            String n = mc.player.getHorizontalFacing().name();
            return n.charAt(0) + n.substring(1).toLowerCase(Locale.ROOT);
        }), false);
        add(new TextHud("Speed", "Horizontal speed in blocks per second",
                () -> String.format(Locale.ROOT, "%.2f b/s", speed())), false);
        add(new TextHud("Server", "Current server address", () -> {
            var s = mc.getCurrentServerEntry();
            return s == null ? "Singleplayer" : s.address;
        }), false);
        add(new TextHud("Memory", "Java memory usage", () -> {
            Runtime r = Runtime.getRuntime();
            return "RAM " + ((r.totalMemory() - r.freeMemory()) >> 20) + "/" + (r.maxMemory() >> 20) + " MB";
        }), false);
        add(new TextHud("Reach", "Distance to the entity you are aiming at (last value kept)", () -> {
            if (mc.player != null && mc.crosshairTarget instanceof EntityHitResult e)
                lastReach = mc.player.getEyePos().distanceTo(e.getPos());
            return String.format(Locale.ROOT, "Reach %.2f", lastReach);
        }), false);
        add(new TextHud("Held Item", "Item in your main hand with durability", () -> {
            if (mc.player == null) return "";
            var st = mc.player.getMainHandStack();
            if (st.isEmpty()) return "Hand: -";
            String n = st.getName().getString();
            return st.isDamageable() ? n + " " + (st.getMaxDamage() - st.getDamage()) + "/" + st.getMaxDamage() : n;
        }), false);
        add(new TextHud("Biome", "Biome you are standing in", () -> {
            if (mc.player == null || mc.world == null) return "";
            return "Biome: " + mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?");
        }), false);
        add(new TextHud("Light Level", "Light level at your position", () ->
                mc.player == null || mc.world == null ? "" : "Light " + mc.world.getLightLevel(mc.player.getBlockPos())), false);
        add(new TextHud("Players", "Players on the server list", () ->
                mc.getNetworkHandler() == null ? "" : "Players " + mc.getNetworkHandler().getPlayerList().size()), false);
        add(new Keystrokes(), false);
        add(new ArmorHud(), false);
        add(new PotionHud(), false);

        // ---- Visual ----
        add(new TextHud("Watermark", "Arix Client watermark", Category.VISUAL, () -> "Arix Client ~ ^_^"), true);
        // Backed by the arix-ports mod (mixins adapted from Polyfrost PolyFullBright / PolyCrosshair / PolyNametag)
        add(new PortModule("Fullbright", "True fullbright by overriding the light map (PolyFullBright)", Category.VISUAL, "fullbright")
                .with(new NumberSetting("Level", 15, 0, 15, 1)), false);
        add(new PortModule("Crosshair", "Custom crosshair: size, gap, thickness, color, dot (PolyCrosshair)", Category.VISUAL, "crosshair")
                .with(new NumberSetting("Size", 5, 1, 20, 1))
                .with(new NumberSetting("Gap", 2, 0, 15, 1))
                .with(new NumberSetting("Thickness", 1, 1, 6, 1))
                .with(new BoolSetting("Center Dot", false))
                .with(new BoolSetting("Outline", true))
                .with(new NumberSetting("Red", 255, 0, 255, 5))
                .with(new NumberSetting("Green", 255, 0, 255, 5))
                .with(new NumberSetting("Blue", 255, 0, 255, 5))
                .with(new NumberSetting("Alpha", 255, 32, 255, 5)), false);
        add(new PortModule("Nametag", "Show own nametag, scale it, force a color (PolyNametag)", Category.VISUAL, "nametag")
                .with(new BoolSetting("Show Own", true))
                .with(new NumberSetting("Scale", 1.0, 0.25, 1.5, 0.05))
                .with(new BoolSetting("Override Color", false))
                .with(new NumberSetting("Red", 255, 0, 255, 5))
                .with(new NumberSetting("Green", 255, 0, 255, 5))
                .with(new NumberSetting("Blue", 255, 0, 255, 5)), false);
        add(new Zoom(), true);
        add(new WeatherControl(), false);
        add(new TimeChanger(), false);

        // ---- Utility ----
        add(new ToggleSprint(), false);
        add(new AutoRespawn(), false);
        add(new DynamicFps(), false);
    }

    private static double speed() {
        var p = MinecraftClient.getInstance().player;
        if (p == null) return 0;
        long now = System.nanoTime();
        if (now - lt >= 100_000_000L) {
            double dt = (now - lt) / 1e9;
            speed = Math.hypot(p.getX() - lx, p.getZ() - lz) / dt;
            lx = p.getX(); lz = p.getZ(); lt = now;
        }
        return speed;
    }

    private static void add(Module m, boolean enabledByDefault) {
        if (m instanceof HudModule h) {
            h.x = 4 + (hudIndex / 6) * 110;
            h.y = 4 + (hudIndex % 6) * 26;
            hudIndex++;
        }
        ALL.add(m);
        if (enabledByDefault) m.setEnabled(true);
    }

    public static List<Module> all() { return ALL; }

    public static List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) out.add(m);
        return out;
    }

    public static List<HudModule> enabledHuds() {
        List<HudModule> out = new ArrayList<>();
        for (Module m : ALL) if (m.isEnabled() && m instanceof HudModule h) out.add(h);
        return out;
    }
}
