package com.tacgear.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Замена GuiGraphics из 1.20: тот же набор вызовов поверх PoseStack. */
final class GuiGraphics {
    private final PoseStack pose;

    GuiGraphics(PoseStack pose) { this.pose = pose; }

    PoseStack pose() { return pose; }

    void fill(int x0, int y0, int x1, int y1, int color) { GuiComponent.fill(pose, x0, y0, x1, y1, color); }

    void drawString(Font font, String text, int x, int y, int color) { GuiComponent.drawString(pose, font, text, x, y, color); }

    void drawCenteredString(Font font, String text, int x, int y, int color) { GuiComponent.drawCenteredString(pose, font, text, x, y, color); }

    void drawCenteredString(Font font, Component text, int x, int y, int color) { GuiComponent.drawCenteredString(pose, font, text, x, y, color); }

    void drawManaged(Runnable draw) { draw.run(); }

    void blit(ResourceLocation texture, int x, int y, int w, int h, float u, float v, int uw, int vh, int tw, int th) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.enableBlend();
        GuiComponent.blit(pose, x, y, w, h, u, v, uw, vh, tw, th);
    }

    /** Значки предметов не берут глубину из PoseStack, передаём её отдельно. */
    private void withDepth(java.util.function.Consumer<ItemRenderer> draw) {
        ItemRenderer items = Minecraft.getInstance().getItemRenderer();
        Vector4f origin = new Vector4f(0, 0, 0, 1);
        origin.transform(pose.last().pose());
        float old = items.blitOffset;
        items.blitOffset = origin.z();
        draw.accept(items);
        items.blitOffset = old;
    }

    void renderItem(ItemStack stack, int x, int y) { withDepth(i -> i.renderAndDecorateItem(stack, x, y)); }

    void renderItemDecorations(Font font, ItemStack stack, int x, int y) { withDepth(i -> i.renderGuiItemDecorations(font, stack, x, y)); }

    void renderTooltip(Font font, Component text, int x, int y) {
        if (Minecraft.getInstance().screen != null) Minecraft.getInstance().screen.renderTooltip(pose, text, x, y);
    }

    void renderTooltip(Font font, ItemStack stack, int x, int y) {
        net.minecraft.client.gui.screens.Screen screen = Minecraft.getInstance().screen;
        if (screen != null) screen.renderComponentTooltip(pose, screen.getTooltipFromItem(stack), x, y);
    }
}
