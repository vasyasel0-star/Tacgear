package com.tacgear.client;

import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Отрисовка щита и дубинки. */
public final class PoliceRender {
    private PoliceRender() {}

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/police.png");

    static void item(PoseStack pose, Buffers buffers, int light, boolean shield, float wrist) {
        int overlay = OverlayTexture.NO_OVERLAY;
        pose.pushPose();
        if (!shield) pose.translate(0.5f, 0.5f, 0.5f);
        pose.scale(1, -1, -1);
        if (wrist != 0) { // поворачиваем вокруг точки хвата
            pose.translate(0, PoliceGear.BATON_GRIP / 16f, 0);
            pose.rotateDegrees(com.mojang.math.Axis.XP, wrist);
            pose.translate(0, -PoliceGear.BATON_GRIP / 16f, 0);
        }
        if (shield) {
            MeshRender.emit(Geometry.get("police_shield", false, PoliceGear::shield), pose,
                    buffers.getBuffer(RenderTypes.entityCutout(TEXTURE)), light, overlay, 1, 1, 1, 1);
            float[] glass = Geometry.get("police_shield", true, PoliceGear::shield);
            if (Shaders.active())
                Shaders.emit("police", glass, pose,
                        buffers.getBuffer(RenderTypes.entityCutout(Shaders.glass("police"))), light, overlay);
            else
                MeshRender.emit(glass, pose,
                        buffers.getBuffer(RenderTypes.entityTranslucent(TEXTURE)), light, overlay, 1, 1, 1, 1);
        } else {
            MeshRender.emit(Geometry.get("police_baton", false, PoliceGear::baton), pose,
                    buffers.getBuffer(RenderTypes.entityCutout(TEXTURE)), light, overlay, 1, 1, 1, 1);
        }
        pose.popPose();
    }
}
