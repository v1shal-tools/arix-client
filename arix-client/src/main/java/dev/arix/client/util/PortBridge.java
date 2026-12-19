package dev.arix.client.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.arix.client.ArixClient;
import dev.arix.client.module.Module;
import dev.arix.client.module.ModuleManager;
import dev.arix.client.module.impl.PortModule;
import dev.arix.client.setting.BoolSetting;
import dev.arix.client.setting.NumberSetting;
import dev.arix.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Writes the port modules' state to config/arix-ports.json, which the arix-ports mod re-reads live. */
public final class PortBridge {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("arix-ports.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static String last = "";

    private PortBridge() {}

    public static boolean portsInstalled() { return FabricLoader.getInstance().isModLoaded("arix_ports"); }

    public static void saveIfChanged() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof PortModule p)) continue;
            JsonObject o = new JsonObject();
            o.addProperty("enabled", p.isEnabled());
            for (Setting<?> s : p.settings) {
                String k = key(s.name);
                if (s instanceof BoolSetting b) o.addProperty(k, b.get());
                else if (s instanceof NumberSetting n) o.addProperty(k, n.get());
            }
            root.add(p.key, o);
        }
        String json = GSON.toJson(root);
        if (json.equals(last)) return;
        try {
            Files.writeString(FILE, json);
            last = json;
        } catch (Exception e) {
            ArixClient.LOG.error("Failed to write arix-ports.json", e);
        }
    }

    /** "Center Dot" -> "centerdot": must match the keys read by PortConfig in arix-ports. */
    static String key(String settingName) {
        return settingName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
