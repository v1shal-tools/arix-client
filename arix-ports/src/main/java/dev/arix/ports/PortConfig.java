package dev.arix.ports;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Settings shared with the Arix Client GUI through config/arix-ports.json (re-read when the file changes). */
public final class PortConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("arix-ports.json");
    private static long lastCheck, lastModified = -1;

    // FullBright
    public static volatile boolean fullbrightEnabled;
    public static volatile float fullbrightLevel = 15f;

    // Crosshair
    public static volatile boolean crosshairEnabled, crosshairDot, crosshairOutline = true;
    public static volatile int crosshairSize = 5, crosshairGap = 2, crosshairThickness = 1;
    public static volatile int crosshairColor = 0xFFFFFFFF;

    // Nametag
    public static volatile boolean nametagEnabled, nametagShowOwn = true, nametagOverrideColor;
    public static volatile float nametagScale = 1f;
    public static volatile int nametagColor = 0xFFFFFF;

    private PortConfig() {}

    public static void forceRefresh() { lastCheck = 0; lastModified = -1; refresh(); }

    /** Cheap: checks the file at most twice a second. */
    public static void refresh() {
        long now = System.currentTimeMillis();
        if (now - lastCheck < 500) return;
        lastCheck = now;
        try {
            if (!Files.exists(FILE)) return;
            long mod = Files.getLastModifiedTime(FILE).toMillis();
            if (mod == lastModified) return;
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            load(root);
            lastModified = mod; // only after a successful parse, so a half-written file is retried
        } catch (Exception ignored) {
        }
    }

    private static void load(JsonObject root) {
        JsonObject fb = sec(root, "fullbright");
        fullbrightEnabled = bool(fb, "enabled", false);
        fullbrightLevel = (float) num(fb, "level", 15, 0, 15);

        JsonObject ch = sec(root, "crosshair");
        crosshairEnabled = bool(ch, "enabled", false);
        crosshairDot = bool(ch, "centerdot", false);
        crosshairOutline = bool(ch, "outline", true);
        crosshairSize = (int) num(ch, "size", 5, 1, 32);
        crosshairGap = (int) num(ch, "gap", 2, 0, 32);
        crosshairThickness = (int) num(ch, "thickness", 1, 1, 8);
        crosshairColor = argb(ch, (int) num(ch, "alpha", 255, 0, 255));

        JsonObject nt = sec(root, "nametag");
        nametagEnabled = bool(nt, "enabled", false);
        nametagShowOwn = bool(nt, "showown", true);
        nametagOverrideColor = bool(nt, "overridecolor", false);
        nametagScale = (float) num(nt, "scale", 1, 0.1, 2);
        nametagColor = argb(nt, 255) & 0xFFFFFF;
    }

    private static int argb(JsonObject o, int alpha) {
        int r = (int) num(o, "red", 255, 0, 255), g = (int) num(o, "green", 255, 0, 255), b = (int) num(o, "blue", 255, 0, 255);
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    private static JsonObject sec(JsonObject root, String k) {
        return root.has(k) && root.get(k).isJsonObject() ? root.getAsJsonObject(k) : null;
    }

    private static boolean bool(JsonObject o, String k, boolean d) {
        return o != null && o.has(k) ? o.get(k).getAsBoolean() : d;
    }

    private static double num(JsonObject o, String k, double d, double min, double max) {
        double v = o != null && o.has(k) ? o.get(k).getAsDouble() : d;
        return Math.max(min, Math.min(max, v));
    }
}
