package dev.arix.client.util;

import net.fabricmc.loader.api.FabricLoader;

import java.util.List;

/** Real third-party mods that Arix Client ships next to itself (see tools/mods.json). */
public final class BundledMods {
    public record Entry(String name, String modId, String description) {
        public boolean installed() { return FabricLoader.getInstance().isModLoaded(modId); }
    }

    // modId values are best-effort: if one is wrong the card just shows red even when the mod is installed.
    public static final List<Entry> LIST = List.of(
            new Entry("Sodium", "sodium", "Modern rendering engine, big FPS boost"),
            new Entry("Lithium", "lithium", "Game logic, physics and AI optimizations"),
            new Entry("FerriteCore", "ferritecore", "Lower memory usage"),
            new Entry("ImmediatelyFast", "immediatelyfast", "Faster HUD / immediate-mode rendering"),
            new Entry("Entity Culling", "entityculling", "Skips rendering hidden entities"),
            new Entry("ModernFix", "modernfix", "Faster loading, less memory"),
            new Entry("Controlify", "controlify", "Controller support"),
            new Entry("Simple Voice Chat", "voicechat", "Proximity voice chat"),
            new Entry("3D Skin Layers", "skinlayers3d", "3D skin overlay layers"),
            new Entry("Wavey Capes", "waveycapes", "Physics-animated capes"),
            new Entry("Arix Ports", "arix_ports", "FullBright, Crosshair, Nametag (required for those modules)"),
            new Entry("PolyHitbox", "polyhitbox", "Customizable entity hitboxes"),
            new Entry("PolyBlur", "polyblur", "Motion blur"),
            new Entry("Snapper", "snapper", "Screenshot manager and viewer")
    );

    private BundledMods() {}
}
