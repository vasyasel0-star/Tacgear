package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.ParachuteItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;

/** Ранец парашюта: модель и текстура для предмета, спины и купола. */
public final class ParachuteRender {
    private ParachuteRender() {}

    private static BlockEntityWithoutLevelRenderer item;

    static ResourceLocation texture(ItemStack stack) {
        return new ResourceLocation(TacGear.ID, "textures/chute/" + ParachuteItem.style(stack) + ".png");
    }

    static float[] pack() {
        return Geometry.get("chutepack", false, Designs::chutePack);
    }

    public static BlockEntityWithoutLevelRenderer item() {
        if (item == null) {
            Minecraft mc = Minecraft.getInstance();
            item = new BlockEntityWithoutLevelRenderer(mc.getBlockEntityRenderDispatcher(), mc.getEntityModels()) {
                @Override
                public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers,
                                         int light, int overlay) {
                    if (context == ItemTransforms.TransformType.GUI) {
                        Icons.draw(pose, buffers, "parachute_" + ParachuteItem.style(stack));
                        return;
                    }
                    pose.pushPose();
                    pose.translate(0.5, 0, 0.5);
                    pose.translate(0, 13 / 16f, 4.4f / 16f);
                    pose.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(180));
                    MeshRender.emit(pack(), pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture(stack))),
                            light, overlay, 1, 1, 1, 1);
                    pose.popPose();
                }
            };
        }
        return item;
    }
}
