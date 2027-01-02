package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.ParachuteItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Ранец парашюта и рюкзак как предметы; текстуры купола. */
final class ParachuteRender {
    private ParachuteRender() {}

    static Identifier texture(String style) {
        return Identifier.fromNamespaceAndPath(TacGear.ID, "textures/chute/" + style + ".png");
    }

    static Identifier texture(ItemStack stack) {
        return texture(ParachuteItem.style(stack));
    }

    static void item(PoseStack pose, Buffers buffers, int light, String style) {
        pose.pushPose();
        pose.translate(0.5f, 0, 0.5f);
        pose.translate(0, 13 / 16f, 4.4f / 16f);
        pose.rotateDegrees(com.mojang.math.Axis.XP, 180);
        MeshRender.emit(Geometry.get("chutepack", false, Designs::chutePack), pose,
                buffers.getBuffer(RenderTypes.entityCutout(texture(style))), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();
    }

    static void backpack(PoseStack pose, Buffers buffers, int light, String camo, int shape) {
        pose.pushPose();
        pose.translate(0.5f, 0, 0.5f);
        pose.translate(0, 13 / 16f, 2.7f / 16f);
        pose.rotateDegrees(com.mojang.math.Axis.XP, 180);
        MeshRender.emit(Geometry.get("pack:2.0:" + shape, false, m -> Designs.pack(m, 2, shape)), pose,
                buffers.getBuffer(RenderTypes.entityCutout(
                        Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + camo + ".png"))),
                light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();
    }
}
