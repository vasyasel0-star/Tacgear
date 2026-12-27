package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacGear;
import com.tacgear.ThrowingItem;
import com.tacgear.ThrownWeapon;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import com.tacgear.core.ThrowAnim;
import com.tacgear.core.ThrowModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Отрисовка томагавка и ножа: в руке, в инвентаре и в полёте. */
public final class ThrowRender {
    private ThrowRender() {}

    private static final ResourceLocation SKIN = new ResourceLocation(TacGear.ID, "textures/misc/throw.png");

    private static void mesh(PoseStack pose, MultiBufferSource buffers, int light, boolean axe) {
        mesh(pose, buffers, light, axe, false);
    }

    /** far: упрощённая модель для лежащих и летящих вдалеке. */
    private static void mesh(PoseStack pose, MultiBufferSource buffers, int light, boolean axe, boolean far) {
        Consumer<Mesh> design = axe ? ThrowModels::tomahawk : ThrowModels::knife;
        MeshRender.emit(Geometry.get(axe ? "tomahawk" : "throwing_knife", false, far, design), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    private static final class Items extends BlockEntityWithoutLevelRenderer {
        Items() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            // тип берём из предмета: при регистрации Item поле axe ещё не заполнено
            boolean axe = stack.getItem() instanceof ThrowingItem item && item.axe;
            if (context == ItemTransforms.TransformType.GUI) {
                Icons.draw(pose, buffers, axe ? "tomahawk" : "throwing_knife");
                return;
            }
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            if (context == ItemTransforms.TransformType.GUI || context == ItemTransforms.TransformType.FIXED) {
                // в инвентаре показываем сбоку, по диагонали
                pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(-45));
                pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(90));
            }
            pose.scale(1, -1, -1);
            if (context == ItemTransforms.TransformType.GUI || context == ItemTransforms.TransformType.FIXED)
                pose.translate(0, axe ? 0 : 1.7f / 16, axe ? 1.6f / 16 : 0);
            mesh(pose, buffers, light, axe, context == ItemTransforms.TransformType.GROUND);
            pose.popPose();
        }
    }

    public static IClientItemExtensions item() {
        return new IClientItemExtensions() {
            private Items renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) renderer = new Items();
                return renderer;
            }
        };
    }

    private static float scale(boolean axe) {
        return axe ? 0.047f : 0.0437f;
    }

    /** Поза кисти: локальная ось -Y идёт к лезвию, -Z к кромке. */
    private static Quaternionf turn(int right, float[] v) {
        Vector3f d = new Vector3f(right * v[3], v[4], v[5]).normalize();
        Vector3f edge = new Vector3f(right * v[6], v[7], v[8]).normalize();
        return Hands.basis(d.negate(), edge.negate());
    }

    /** Обычная майнкрафтовская рука и оружие в ней; v из {@link ThrowAnim}. */
    static void hand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                     float[] v, boolean axe, boolean weapon, float flip) {
        Vector3f hand = new Vector3f(right * v[0], v[1], v[2]);
        Quaternionf turn = turn(right, v);
        if (axe) { // топор держим с выносом вправо
            Vector3f dir = new Vector3f(hand).sub(right * 0.92f, -1.10f, -0.22f).normalize();
            Vector3f wrist = new Vector3f(dir).mul(-0.015f).add(hand);
            Hands.arm(pose, buffers, light, player, -right, wrist, dir, new Vector3f(right * 0.6f, -0.2f, -1), 0.85f, 1.7f, null);
        } else {
            // рука рисуется тем же способом, что и с топором
            float[] r = ThrowAnim.rest(false), f = ThrowAnim.fist();
            Vector3f rest = new Vector3f(right * r[0], r[1], r[2]);
            Vector3f dir = new Vector3f(right * -0.035f, 0, -0.999f).normalize();
            pose.pushPose();
            if (v.length > 9) { // укол: предплечье смотрит от локтя к кулаку
                dir = new Vector3f(right * (v[15] - v[12]), v[16] - v[13], v[17] - 0.015f - v[14]).normalize();
                Vector3f wrist = new Vector3f(dir).mul(-0.015f).add(right * v[15], v[16], v[17] - 0.015f);
                Hands.arm(pose, buffers, light, player, -right, wrist, dir, new Vector3f(right * 0.6f, -0.2f, -1), 0.77f, 1.55f, null);
            } else { // остальное: рука переносится вместе с ножом, хват не меняется
                Vector3f wrist = new Vector3f(dir).mul(-0.015f).add(rest).add(right * f[0], f[1], f[2]);
                pose.translate(hand.x, hand.y, hand.z);
                Compat.mul(pose, turn(right, v).mul(turn(right, r).conjugate()));
                pose.translate(-rest.x, -rest.y, -rest.z);
                Hands.arm(pose, buffers, light, player, -right, wrist, dir, new Vector3f(right * 0.6f, -0.2f, -1), 0.77f, 1.55f, null);
            }
            pose.popPose();
        }
        float scale = scale(axe);
        pose.pushPose();
        pose.translate(hand.x, hand.y, hand.z);
        // подброс ножа: вылетает из кулака, крутится в воздухе и ловится за клинок
        float[] juggle = ThrowAnim.juggle(flip);
        pose.translate(0, juggle[0], 0);
        Compat.mul(pose, turn);
        pose.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(juggle[1]));
        pose.scale(scale * 16, scale * 16, scale * 16);
        if (weapon) {
            float grip = ThrowModels.gripY(axe) + (ThrowModels.BLADE_GRIP - ThrowModels.gripY(axe)) * juggle[2];
            pose.translate(0, -grip / 16, -ThrowModels.gripZ(axe) / 16);
            mesh(pose, buffers, light, axe);
        }
        pose.popPose();
    }

    private static final ResourceLocation WHITE = new ResourceLocation(TacGear.ID, "textures/misc/white.png");

    /** Точка оружия (в пикселях модели) в пространстве камеры. */
    private static Vector3f point(int right, boolean axe, float[] v, float y, float z) {
        return new Vector3f(0, y - ThrowModels.gripY(axe), z - ThrowModels.gripZ(axe)).mul(scale(axe))
                .rotate(turn(right, v)).add(right * v[0], v[1], v[2]);
    }

    /** Смазанный след за клинком во время взмаха. */
    static void trail(PoseStack pose, MultiBufferSource buffers, int right, boolean axe, int variant, float t) {
        if (Shaders.active()) return; // с шейдерами след был бы сплошной белой полосой
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        int steps = 7;
        float back = 0.15f / steps;
        for (int i = 0; i < steps; i++) {
            float a = t - back * i, b = a - back;
            if (b < 0.30f) break;
            float[] u = ThrowAnim.strike(axe, variant, a), w = ThrowAnim.strike(axe, variant, b);
            float near = 0.34f * (1 - (float) i / steps), far = 0.34f * (1 - (i + 1f) / steps);
            float y0 = axe ? -9.4f : -9.8f, z0 = axe ? -5.0f : -0.2f, y1 = axe ? -2.0f : -4.0f, z1 = axe ? -4.2f : -0.9f;
            put(pose, buffer, point(right, axe, u, y0, z0), near);
            put(pose, buffer, point(right, axe, u, y1, z1), near * 0.3f);
            put(pose, buffer, point(right, axe, w, y1, z1), far * 0.3f);
            put(pose, buffer, point(right, axe, w, y0, z0), far);
        }
    }

    private static void put(PoseStack pose, VertexConsumer buffer, Vector3f at, float alpha) {
        Vector3f p = Compat.pose(pose).transformPosition(at, new Vector3f());
        buffer.vertex(p.x, p.y, p.z, 0.92f, 0.95f, 1, alpha, 0.5f, 0.5f, OverlayTexture.NO_OVERLAY, 0xF000F0, 0, 1, 0);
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
            double distance = entityRenderDispatcher.distanceToSqr(entity);
            if (distance > 48 * 48) return; // такую мелочь издалека всё равно не видно
            pose.pushPose();
            pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(Mth.rotLerp(partial, entity.yRotO, entity.getYRot()) - 90));
            pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(Mth.lerp(partial, entity.xRotO, entity.getXRot())));
            float size = axe ? 0.95f : 0.9f;
            pose.scale(size, size, size);
            if (!entity.landed()) {
                pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(-(entity.tickCount + partial) * (axe ? 42 : 65)));
                pose.translate(0, axe ? -3 / 16f : 0, 0);
            } else if (axe) {
                pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(-35));
                pose.translate(-3f / 16f, -6.5f / 16f, 0);
            } else {
                pose.translate(-6.5f / 16f, 0, 0);
                pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(-90));
            }
            pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(90));
            pose.scale(1, -1, -1);
            mesh(pose, buffers, light, axe, distance > 8 * 8);
            pose.popPose();
            super.render(entity, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ThrownWeapon entity) {
            return SKIN;
        }
    }
}
