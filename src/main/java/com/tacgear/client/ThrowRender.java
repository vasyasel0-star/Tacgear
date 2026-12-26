package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.TacGear;
import com.tacgear.ThrownWeapon;
import com.tacgear.core.ThrowModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

/** Отрисовка томагавка и ножа: в руке, в инвентаре и в полёте. */
public final class ThrowRender {
    private ThrowRender() {}

    private static final ResourceLocation SKIN = new ResourceLocation(TacGear.ID, "textures/misc/throw.png");

    private static void mesh(PoseStack pose, MultiBufferSource buffers, int light, boolean axe) {
        Hands.mesh(pose, buffers, light, SKIN, axe ? "tomahawk" : "throwing_knife",
                axe ? ThrowModels::tomahawk : ThrowModels::knife);
    }

    private static final class Items extends BlockEntityWithoutLevelRenderer {
        private final boolean axe;

        Items(boolean axe) {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            this.axe = axe;
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            if (context == ItemDisplayContext.GUI || context == ItemDisplayContext.FIXED) {
                // в инвентаре показываем сбоку, по диагонали
                pose.mulPose(Axis.ZP.rotationDegrees(-45));
                if (!axe) pose.translate(0, -1 / 16f, 0);
                pose.mulPose(Axis.YP.rotationDegrees(90));
            }
            pose.scale(1, -1, -1);
            mesh(pose, buffers, light, axe);
            pose.popPose();
        }
    }

    public static IClientItemExtensions item(boolean axe) {
        return new IClientItemExtensions() {
            private Items renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Items(axe);
                return renderer;
            }
        };
    }

    /** Руки от первого лица; v из {@link com.tacgear.core.ThrowAnim}. */
    static void hand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                     float[] v, boolean axe, boolean weapon) {
        Vector3f hand = new Vector3f(right * v[0], v[1], v[2]);
        Vector3f d = new Vector3f(right * v[3], v[4], v[5]).normalize();
        Vector3f edge = new Vector3f(right * v[6], v[7], v[8]).normalize();
        Hands.arm(pose, buffers, light, player, -right, hand, new Vector3f(-right * 0.35f, 0.55f, -0.75f),
                new Vector3f(right * 0.6f, -0.2f, -1), 0.6f, 1.6f, null);
        if (!weapon) return;
        float scale = 0.038f, grip = axe ? 5.5f : 3.4f;
        Vector3f middle = new Vector3f(d).mul(grip * scale).add(hand);
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.mulPose(Hands.basis(new Vector3f(d).negate(), edge.negate()));
        pose.scale(scale * 16, scale * 16, scale * 16);
        mesh(pose, buffers, light, axe);
        pose.popPose();
    }

    /** Брошенное оружие: кувыркается в полёте, воткнувшись замирает лезвием вперёд. */
    static final class Flying extends EntityRenderer<ThrownWeapon> {
        Flying(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(ThrownWeapon entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
                           int light) {
            boolean axe = entity.axe();
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp(partial, entity.yRotO, entity.getYRot()) - 90));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, entity.xRotO, entity.getXRot())));
            float size = axe ? 0.75f : 0.7f;
            pose.scale(size, size, size);
            if (!entity.landed()) {
                pose.mulPose(Axis.ZP.rotationDegrees(-(entity.tickCount + partial) * (axe ? 42 : 65)));
                pose.translate(0, axe ? -3 / 16f : 0, 0);
            } else if (axe) {
                pose.mulPose(Axis.ZP.rotationDegrees(-35));
                pose.translate(-2.5f / 16f, -6.5f / 16f, 0);
            } else {
                pose.translate(-5.5f / 16f, 0, 0);
                pose.mulPose(Axis.ZP.rotationDegrees(-90));
            }
            pose.mulPose(Axis.YP.rotationDegrees(90));
            pose.scale(1, -1, -1);
            mesh(pose, buffers, light, axe);
            pose.popPose();
            super.render(entity, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownWeapon entity) {
            return SKIN;
        }
    }
}
