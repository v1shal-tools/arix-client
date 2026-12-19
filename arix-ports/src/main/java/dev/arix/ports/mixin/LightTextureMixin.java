package dev.arix.ports.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.arix.ports.PortConfig;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Adapted from Polyfrost PolyFullBright (GPL-3.0): overrides the gamma read inside the light map update. */
@Mixin(LightTexture.class)
public class LightTextureMixin {
    @ModifyExpressionValue(
            method = "updateLightTexture",
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 1))
    private float arix$fullbright(float original) {
        PortConfig.refresh();
        return PortConfig.fullbrightEnabled ? PortConfig.fullbrightLevel : original;
    }
}
