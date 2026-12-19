package dev.arix.client.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ArmorHud extends HudModule {
    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public ArmorHud() { super("Armor", "Your armor pieces with durability"); }

    @Override public void render(DrawContext ctx) {
        panel(ctx, 20, 4 * 18 + 2);
        if (mc.player == null) return;
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getEquippedStack(SLOTS[i]);
            if (st.isEmpty()) continue;
            ctx.drawItem(st, x + 2, y + 1 + i * 18);
            ctx.drawStackOverlay(mc.textRenderer, st, x + 2, y + 1 + i * 18);
        }
    }
}
