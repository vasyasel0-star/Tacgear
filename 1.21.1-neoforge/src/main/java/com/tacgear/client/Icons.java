package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacGear;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Плоская иконка для 3D-предмета: картинка textures/item с полями, за клетку не вылезает. */
final class Icons {
    private Icons() {}

    static void draw(PoseStack pose, MultiBufferSource buffers, String name) {
        VertexConsumer out = buffers.getBuffer(RenderType.text(
                ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/item/" + name + ".png")));
        Matrix4f m = pose.last().pose();
        float[][] corners = {{0, 1, 0, 0}, {0, 0, 0, 1}, {1, 0, 1, 1}, {1, 1, 1, 0}};
        for (float[] c : corners)
            out.addVertex(m, c[0], c[1], 0.5f).setColor(255, 255, 255, 255).setUv(c[2], c[3]).setLight(0xF000F0);
    }
}
