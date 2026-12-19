package dev.arix.ports.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.arix.ports.render.CrosshairRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Adapted from Polyfrost PolyCrosshair (GPL-3.0): swaps the vanilla crosshair sprite for a custom one. */
@Mixin(value = Gui.class, priority = 1500)
public abstract class CrosshairMixin {
    @WrapWithCondition(
            method = "renderCrosshair",
            at = @At(value = "INVOKE", ordinal = 0,
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private boolean arix$replaceCrosshair(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h) {
        return !CrosshairRenderer.render(graphics);
    }
}
