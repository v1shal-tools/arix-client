# Arix Ports

Mojang-mapped Fabric mod for Minecraft 1.21.11. GPL-3.0-or-later.

Adapted from Polyfrost (https://github.com/Polyfrost), GPL-3.0:
- PolyFullBright: `LightTextureMixin` (light map override, level 0-15)
- PolyCrosshair: `CrosshairMixin` + a simplified `CrosshairRenderer` (cross, gap, thickness, dot, outline, color)
- PolyNametag: `SelfNametagMixin` (show own nametag), `NametagScaleMixin`, `NametagColorMixin`

OneConfig and Kotlin are not needed. Settings come from `config/arix-ports.json`, written by the Arix Client GUI.

## Build
`gradlew build` -> `build/libs/arix-ports-1.0.0.jar`. Put it in `mods/` next to the Arix Client jar.
Copy the Loom plugin id/version from your own project if they differ from build.gradle.

## Not ported (use the real mods)
PolyHitbox (gizmo renderer), PolyBlur (shader pipeline), Snapper (screenshot GUI, MPL-2.0).

## Likely trouble spots (not compiled here)
Mixin targets are copied from the Polyfrost 1.21.11 branches: `LightTexture.updateLightTexture` (floatValue ordinal 1),
`Gui.renderCrosshair` (blitSprite ordinal 0), `NameTagFeatureRenderer.Storage.add`,
`LivingEntityRenderer.shouldShowName`. If a mixin fails with "no targets matched", the target name or ordinal differs
in your exact 1.21.11 build.
