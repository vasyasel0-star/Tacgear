package com.tacgear.client;

import com.tacgear.BagTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

/** Сетка 9×3 с содержимым рюкзака в подсказке. */
record ClientBagTooltip(BagTooltip data) implements ClientTooltipComponent {
    @Override
    public int getHeight() {
        return 3 * 18 + 4;
    }

    @Override
    public int getWidth(Font font) {
        return 9 * 18;
    }

    @Override
    public void renderImage(Font font, int x, int y, com.mojang.blaze3d.vertex.PoseStack pose,
                            net.minecraft.client.renderer.entity.ItemRenderer items, int depth) {
        GuiGraphics g = new GuiGraphics(pose);
        pose.pushPose();
        pose.translate(0, 0, depth);
        for (int i = 0; i < data.items().size(); i++) {
            int sx = x + i % 9 * 18, sy = y + i / 9 * 18;
            g.fill(sx, sy, sx + 17, sy + 17, 0x40FFFFFF);
            ItemStack stack = data.items().get(i);
            g.renderItem(stack, sx, sy);
            g.renderItemDecorations(font, stack, sx, sy);
        }
        pose.popPose();
    }
}
