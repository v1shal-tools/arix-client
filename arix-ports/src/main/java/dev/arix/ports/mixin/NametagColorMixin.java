package dev.arix.ports.mixin;

import dev.arix.ports.PortConfig;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Optional;
import java.util.regex.Pattern;

/** Adapted from Polyfrost PolyNametag (GPL-3.0): forces one text color on every nametag. */
@Mixin(NameTagFeatureRenderer.Storage.class)
public abstract class NametagColorMixin {
    @Unique private static final Pattern COLOR_CODE = Pattern.compile("\u00a7[0-9a-fA-F]");

    @ModifyVariable(method = "add", at = @At("HEAD"), argsOnly = true)
    private Component arix$overrideColor(Component original) {
        PortConfig.refresh();
        if (!PortConfig.nametagEnabled || !PortConfig.nametagOverrideColor) return original;
        TextColor color = TextColor.fromRgb(PortConfig.nametagColor);
        MutableComponent result = Component.empty();
        original.visit((style, text) -> {
            result.append(Component.literal(COLOR_CODE.matcher(text).replaceAll("\u00a7r")).setStyle(style.withColor(color)));
            return Optional.empty();
        }, Style.EMPTY);
        return result;
    }
}
