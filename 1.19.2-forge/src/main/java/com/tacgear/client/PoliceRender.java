package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Отрисовка щита и дубинки. */
public final class PoliceRender {
    private PoliceRender() {}

    private static final ResourceLocation TEXTURE = new ResourceLocation(TacGear.ID, "textures/misc/police.png");

    private static final class Items extends BlockEntityWithoutLevelRenderer {
        private final boolean shield;

        Items(boolean shield) {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.shield = shield;
        }

        @Override
        public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            if (context == ItemTransforms.TransformType.GUI) {
                Icons.draw(pose, buffers, shield ? "police_shield" : "police_baton");
                return;
            }
            pose.pushPose();
            if (!shield) pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            if (!shield && BatonMotion.wrist != 0 && (context == ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND
                    || context == ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND)) {
                // поворачиваем вокруг точки хвата
                pose.translate(0, PoliceGear.BATON_GRIP / 16f, 0);
                pose.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(BatonMotion.wrist));
                pose.translate(0, -PoliceGear.BATON_GRIP / 16f, 0);
            }
            if (shield) {
                MeshRender.emit(Geometry.get("police_shield", false, PoliceGear::shield), pose,
                        buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 1, 1, 1, 1);
                float[] glass = Geometry.get("police_shield", true, PoliceGear::shield);
                if (Shaders.active())
                    Shaders.emit("police", glass, pose,
                            buffers.getBuffer(RenderType.entityCutoutNoCull(Shaders.glass("police"))), light, overlay);
                else
                    MeshRender.emit(glass, pose,
                            buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light, overlay, 1, 1, 1, 1);
            } else {
                MeshRender.emit(Geometry.get("police_baton", false, PoliceGear::baton), pose,
                        buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay, 1, 1, 1, 1);
            }
            pose.popPose();
        }
    }

    public static IClientItemExtensions item(boolean shield) {
        return new IClientItemExtensions() {
            private Items renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Items(shield);
                return renderer;
            }
        };
    }
}
