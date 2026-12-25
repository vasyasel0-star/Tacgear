package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import com.tacgear.core.Medkit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Рисует гладкую модель аптечки вместо кубической. */
final class MedkitRenderer extends BlockEntityWithoutLevelRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(TacGear.ID, "textures/misc/medkit.png");

    MedkitRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.scale(1, -1, -1);
        MeshRender.emit(Geometry.get("medkit", false, Medkit::build), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 1, 1, 1, 1);
        pose.popPose();
    }
}
