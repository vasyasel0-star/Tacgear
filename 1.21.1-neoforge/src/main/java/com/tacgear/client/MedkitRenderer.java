package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Закрытая аптечка в инвентаре, на земле и в руке. */
public final class MedkitRenderer extends BlockEntityWithoutLevelRenderer {
    public static final net.neoforged.neoforge.client.extensions.common.IClientItemExtensions EXTENSIONS =
            new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
                private MedkitRenderer renderer;

                @Override
                public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    if (renderer == null) renderer = new MedkitRenderer();
                    return renderer;
                }
            };

    private MedkitRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                             int light, int overlay) {
        if (context == ItemDisplayContext.GUI) {
            Icons.draw(pose, buffers, "medkit");
            return;
        }
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.scale(1, -1, -1);
        MedkitView.bag(pose, buffers, light, 0, 0, overlay);
        pose.popPose();
    }
}
