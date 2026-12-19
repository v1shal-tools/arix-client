package dev.arix.ports.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.arix.ports.PortConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Adapted from Polyfrost PolyNametag (GPL-3.0): shows your own nametag unless a server draws one already. */
@Mixin(LivingEntityRenderer.class)
public abstract class SelfNametagMixin<T extends LivingEntity> {
    @Unique private static final double HEAD_RADIUS = 0.75, HEAD_TOP = 1.25;

    @ModifyReturnValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("RETURN"))
    private boolean arix$showOwn(boolean original, T entity) {
        PortConfig.refresh();
        if (PortConfig.nametagEnabled && PortConfig.nametagShowOwn && entity == Minecraft.getInstance().player)
            return !arix$hasServerNametag(entity);
        return original;
    }

    @Unique
    private static boolean arix$hasServerNametag(Entity entity) {
        AABB box = new AABB(
                entity.getX() - HEAD_RADIUS, entity.getY() + entity.getBbHeight() * 0.5, entity.getZ() - HEAD_RADIUS,
                entity.getX() + HEAD_RADIUS, entity.getY() + entity.getBbHeight() + HEAD_TOP, entity.getZ() + HEAD_RADIUS);
        String name = entity.getScoreboardName();
        return !entity.level().getEntities(entity, box, other -> {
            if (other == entity) return false;
            String text = arix$nametagText(other);
            String stripped = text == null ? null : ChatFormatting.stripFormatting(text);
            return stripped != null && stripped.contains(name);
        }).isEmpty();
    }

    @Unique
    private static String arix$nametagText(Entity e) {
        if (e instanceof Display.TextDisplay td) {
            var state = td.textRenderState();
            return state == null ? null : state.text().getString();
        }
        if (e instanceof ArmorStand stand)
            return stand.isCustomNameVisible() && stand.getCustomName() != null ? stand.getCustomName().getString() : null;
        return null;
    }
}
