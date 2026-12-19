package dev.arix.client.config;

import com.google.gson.*;
import dev.arix.client.ArixClient;
import dev.arix.client.hud.HudModule;
import dev.arix.client.module.Module;
import dev.arix.client.module.ModuleManager;
import dev.arix.client.setting.Setting;
import dev.arix.client.util.PortBridge;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("arix-client.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            JsonObject root = JsonParser.parseReader(r).getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                JsonObject o = root.getAsJsonObject(m.name);
                if (o == null) continue;
                if (m instanceof HudModule h) {
                    if (o.has("x")) h.x = o.get("x").getAsInt();
                    if (o.has("y")) h.y = o.get("y").getAsInt();
                }
                JsonObject s = o.has("settings") ? o.getAsJsonObject("settings") : null;
                if (s != null) for (Setting<?> st : m.settings) if (s.has(st.name)) st.load(s.get(st.name));
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
            }
        } catch (Exception e) {
            ArixClient.LOG.error("Failed to load config", e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            if (m instanceof HudModule h) { o.addProperty("x", h.x); o.addProperty("y", h.y); }
            JsonObject s = new JsonObject();
            for (Setting<?> st : m.settings) s.add(st.name, st.save());
            o.add("settings", s);
            root.add(m.name, o);
        }
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(root, w);
        } catch (Exception e) {
            ArixClient.LOG.error("Failed to save config", e);
        }
        PortBridge.saveIfChanged();
    }
}
