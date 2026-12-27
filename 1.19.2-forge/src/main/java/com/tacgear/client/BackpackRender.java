package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.BackpackBlock;
import com.tacgear.BackpackBlockEntity;
import com.tacgear.BackpackItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;

/** 3D-модель рюкзака для предмета и поставленного блока. */
public final class BackpackRender {
    private BackpackRender() {}

    private static BlockEntityWithoutLevelRenderer item;

    public static BlockEntityWithoutLevelRenderer item() {
        if (item == null) {
            Minecraft mc = Minecraft.getInstance();
            item = new BlockEntityWithoutLevelRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels()) {
                @Override
                public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers,
                                         int light, int overlay) {
                    if (context == ItemTransforms.TransformType.GUI) Icons.draw(pose, buffers, "backpack_" + BackpackItem.camo(stack));
                    else draw(stack, 0, pose, buffers, light, overlay);
                }
            };
        }
        return item;
    }

    static BlockEntityRenderer<BackpackBlockEntity> block() {
        return (be, partial, pose, buffers, light, overlay) -> draw(be.bag(),
                180 - be.getBlockState().getValue(BackpackBlock.FACING).toYRot(), pose, buffers, light, overlay);
    }

    static float[] mesh(float back, int shape) {
        return Geometry.get("pack:" + back + ":" + shape, false, m -> Designs.pack(m, back, shape));
    }

    static ResourceLocation texture(ItemStack stack) {
        return new ResourceLocation(TacGear.ID, "textures/armor/" + BackpackItem.camo(stack) + ".png");
    }

    private static void draw(ItemStack stack, float yaw, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(yaw));
        pose.translate(0, 13 / 16f, 2.7f / 16f);
        pose.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(180));
        MeshRender.emit(mesh(2, BackpackItem.shape(stack)), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(texture(stack))), light, overlay, 1, 1, 1, 1);
        pose.popPose();
    }
}
