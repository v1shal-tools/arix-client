# Arix Client (source drop-in)

Open source (GPL-3.0-or-later) Fabric client mod for Minecraft 1.21.11.

## Install into your project
1. Copy `src/main/java/dev/arix/client` and `src/main/resources/assets` into your Gradle project.
2. Merge `fabric.mod.json` with yours (or replace it). Keep your existing build.gradle / loom / mappings.
3. `gradlew build`

## Controls
- RIGHT SHIFT: open the Arix GUI (LMB toggle module, RMB module settings, Edit HUD button)
- C: zoom (Zoom module)
- Config is saved to `config/arix-client.json`

## Optimization tab and bundled mods
The Optimization tab in the GUI shows which real mods (Sodium, Lithium, FerriteCore, ImmediatelyFast, Entity Culling,
ModernFix, Controlify, Simple Voice Chat, 3D Skin Layers, Wavey Capes, ...) are loaded. `tools/install-mods.ps1`
downloads the latest Fabric build of each from Modrinth into your mods folder and verifies the SHA-512 hash.
Edit `tools/mods.json` to change the list. Check each mod's license before redistributing it in your own pack.
If you also ship ASSEMBLY (the Simple Voice Chat fork), leave Simple Voice Chat out of the list.

## Native modules
HUD: FPS, CPS, Coordinates, Ping, Clock, Direction, Speed, Server, Memory, Reach, Held Item, Biome, Light Level,
Players, Keystrokes, Armor, Potions. Visual: Watermark, Fullbright, Zoom, Weather (PolyWeather-style),
Time Changer (PolyTime-style). Utility: Toggle Sprint (PolySprint-style), Auto Respawn, Dynamic FPS.

## Arix Ports (separate mod, Mojang mappings)
`../arix-ports` holds the mixin features adapted from Polyfrost's PolyFullBright, PolyCrosshair and PolyNametag
(GPL-3.0). It is a second jar because those sources use Mojang mappings while this core uses Yarn names; at runtime
both are remapped, so they coexist. The Fullbright, Crosshair and Nametag modules in the GUI write
`config/arix-ports.json`, and arix-ports re-reads it live. Without the arix-ports jar those three modules do nothing.
PolyHitbox, PolyBlur and Snapper are bundled as real mods (they need OneConfig + Fabric Language Kotlin).

## Adding a module
Extend `Module` (utility/visual) or `HudModule` (HUD element), then register it in `ModuleManager.init()`.

## Credits
- Polyfrost PolyFullBright, PolyCrosshair, PolyNametag (GPL-3.0): https://github.com/Polyfrost
- Add Cyemer / Rich Modern here if you adapt code from them, with their licenses.

## Version-sensitive spots (written for 1.21.11, not compiled against it)
- `KeyBinding.Category` (ArixClient.CATEGORY): 1.21.9+ API.
- `HudRenderCallback` (package `...rendering.v1`; newer Fabric API moves it under `rendering.v1.hud`, or use `HudElementRegistry`).
- `Window#getHandle()` in `Input`.
- `TimeChanger` (`World#setTimeOfDay`) and `WeatherControl` (`setRainGradient`) may have changed in 1.21.11.
- Mappings are Yarn names; for Mojang mappings rename the classes accordingly.
