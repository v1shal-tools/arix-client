package dev.arix.ports.mixin;

import dev.arix.ports.PortConfig;
import net.minecraft.client.renderer.feature.NameTagFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Adapted from Polyfrost PolyNametag (GPL-3.0): scales nametags. */
@Mixin(NameTagFeatureRenderer.Storage.class)
public abstract class NametagScaleMixin {
    @Unique private static final String SCALE = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V";

    @ModifyArg(method = "add", at = @At(value = "INVOKE", target = SCALE), index = 0)
    private float arix$scaleX(float x) { return arix$scale(x); }

    @ModifyArg(method = "add", at = @At(value = "INVOKE", target = SCALE), index = 1)
    private float arix$scaleY(float y) { return arix$scale(y); }

    @ModifyArg(method = "add", at = @At(value = "INVOKE", target = SCALE), index = 2)
    private float arix$scaleZ(float z) { return arix$scale(z); }

    @Unique
    private static float arix$scale(float v) {
        PortConfig.refresh();
        return PortConfig.nametagEnabled ? v * PortConfig.nametagScale : v;
    }
}
