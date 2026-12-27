package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.LighterItem;
import com.tacgear.TacGear;
import com.tacgear.core.GearAnim;
import com.tacgear.core.Lighter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import org.joml.Vector3f;

/** Модель, анимация и пламя зажигалки. */
public final class LighterRender {
    private LighterRender() {}

    private static final ResourceLocation TEXTURE = new ResourceLocation(TacGear.ID, "textures/misc/lighter.png");
    private static final ResourceLocation FLAME = new ResourceLocation(TacGear.ID, "textures/misc/flame.png");
    private static final ResourceLocation GLOW = new ResourceLocation(TacGear.ID, "textures/misc/glow.png");
    private static final int USE_TICKS = 8;
    private static final float SCALE = 0.36f;
    /** Точка корпуса (в пикселях модели), за которую держит кулак. */
    private static final float GRIP_Y = 5.1f;

    /** По индексу InteractionHand.ordinal(). */
    private static final float[] age = new float[2];
    private static final int[] use = {USE_TICKS, USE_TICKS};

    static void tick(Minecraft mc) {
        if (mc.player == null || mc.isPaused()) return;
        for (InteractionHand hand : InteractionHand.values()) {
            int i = hand.ordinal();
            if (mc.player.getItemInHand(hand).getItem() instanceof LighterItem) age[i] = Math.min(1000, age[i] + 1);
            else age[i] = Math.max(0, Math.min(age[i], 8) - 2.5f); // крышка захлопывается, пока рука уходит
            if (use[i] < USE_TICKS) use[i]++;
            if (mc.player.swinging && mc.player.swingingArm == hand && mc.player.swingTime <= 1 && use[i] > 3) use[i] = 0;
        }
    }

    /** От первого лица. side: +1 правая сторона экрана, -1 левая. */
    static void firstPerson(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player,
                            InteractionHand hand, int side, float partial, float down) {
        int i = hand.ordinal();
        boolean held = player.getItemInHand(hand).getItem() instanceof LighterItem;
        float a = held ? age[i] + partial : age[i];
        float u = use[i] >= USE_TICKS ? 0 : (use[i] + partial) / USE_TICKS;
        float[] k = GearAnim.lighter(a, u);
        float time = player.tickCount + partial;

        Vector3f at = new Vector3f(side * k[0], k[1] + Mth.sin(time * 0.08f) * 0.005f - down, k[2]);
        Vector3f dir = new Vector3f(side * k[3], k[4], k[5]);
        Vector3f up = new Vector3f(0, 1, 0);
        Hands.arm(pose, buffers, light, player, -side, new Vector3f(at).sub(new Vector3f(dir).normalize().mul(0.06f)),
                dir, new Vector3f(0, -0.3f, -1), 0.6f, 1.9f, null);

        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        Compat.mul(pose, Hands.grip(at, up));            // стоит ровно, лицом к игроку
        pose.mulPose(com.mojang.math.Vector3f.XP.rotationDegrees(180));  // ось Y модели смотрит вниз
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(0, -GRIP_Y / 16f, 0);
        model(pose, buffers, light, k[6], time * 40 * (k[8] > 0 ? 1 : 0));
        Vector3f wick = Compat.pose(pose).transformPosition(
                new Vector3f(Lighter.WICK_X / 16f, Lighter.WICK_Y / 16f, 0));
        pose.popPose();

        PoseStack view = new PoseStack(); // пламя всегда смотрит на камеру и тянется вверх
        if (k[8] > 0) sparks(view, buffers, wick, k[8], player);
        float height = player.isUnderWater() ? 0 : k[7];
        if (height <= 0) return;
        float flicker = 1 + Mth.sin(time * 1.7f) * 0.06f + Mth.sin(time * 4.3f) * 0.04f;
        float sway = Mth.sin(time * 0.9f) * 0.004f - (float) Mth.clamp(player.getDeltaMovement().horizontalDistance(), 0, 0.3) * 0.02f * side;
        float w = 0.05f * height * (2 - flicker), h = 0.125f * height * flicker;
        quad(view, buffers.getBuffer(RenderType.entityTranslucentEmissive(GLOW)),
                new Vector3f(wick.x, wick.y + h * 0.4f, wick.z + 0.005f), 0.19f * height, 0.19f * height, 0, 0.3f * flicker);
        Vector3f base = new Vector3f(wick.x, wick.y - 0.007f, wick.z + 0.016f);
        flame(view, buffers.getBuffer(RenderType.entityTranslucentEmissive(FLAME)), base, w, h, sway);
    }

    private static void model(PoseStack pose, MultiBufferSource buffers, int light, float lid, float wheel) {
        Hands.mesh(pose, buffers, light, TEXTURE, "lighter_body", Lighter::body);
        pose.pushPose();
        pose.translate(Lighter.HINGE_X / 16f, 0, 0);
        pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(-lid));
        Hands.mesh(pose, buffers, light, TEXTURE, "lighter_lid", Lighter::lid);
        pose.popPose();
        pose.pushPose();
        pose.translate(Lighter.WHEEL_X / 16f, Lighter.WHEEL_Y / 16f, 0);
        pose.mulPose(com.mojang.math.Vector3f.ZP.rotationDegrees(wheel));
        Hands.mesh(pose, buffers, light, TEXTURE, "lighter_wheel", Lighter::wheel);
        pose.popPose();
    }

    private static void sparks(PoseStack view, MultiBufferSource buffers, Vector3f wick, float strength, LocalPlayer player) {
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucentEmissive(GLOW));
        for (int n = 0; n < 7; n++) {
            float x = wick.x + 0.012f + (player.getRandom().nextFloat() - 0.5f) * 0.06f;
            float y = wick.y + player.getRandom().nextFloat() * 0.05f;
            float s = 0.012f * strength;
            quad(view, out, new Vector3f(x, y, wick.z + 0.04f), s, s, 0, 1);
        }
    }

    /** Квадрат с центром в c в плоскости XY. */
    private static void quad(PoseStack pose, VertexConsumer out, Vector3f c, float w, float h, float z, float alpha) {
        vertex(pose, out, c.x - w / 2, c.y + h / 2, c.z + z, 0, 0, alpha);
        vertex(pose, out, c.x - w / 2, c.y - h / 2, c.z + z, 0, 1, alpha);
        vertex(pose, out, c.x + w / 2, c.y - h / 2, c.z + z, 1, 1, alpha);
        vertex(pose, out, c.x + w / 2, c.y + h / 2, c.z + z, 1, 0, alpha);
    }

    /** Язычок пламени: низ в base, верхушка отклоняется на sway. */
    private static void flame(PoseStack pose, VertexConsumer out, Vector3f base, float w, float h, float sway) {
        vertex(pose, out, base.x - w / 2 + sway, base.y + h, base.z, 0, 0, 1);
        vertex(pose, out, base.x - w / 2, base.y, base.z, 0, 1, 1);
        vertex(pose, out, base.x + w / 2, base.y, base.z, 1, 1, 1);
        vertex(pose, out, base.x + w / 2 + sway, base.y + h, base.z, 1, 0, 1);
    }

    private static void vertex(PoseStack pose, VertexConsumer out, float x, float y, float z, float u, float v, float alpha) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        out.vertex(m, x, y, z).color(1, 1, 1, Mth.clamp(alpha, 0, 1)).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(n, 0, 1, 0).endVertex();
    }

    /** В инвентаре и на земле закрыта, в руке (вид со стороны) открыта и горит. */
    private static final class Renderer extends BlockEntityWithoutLevelRenderer {
        Renderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers,
                                 int light, int overlay) {
            boolean lit = context == ItemTransforms.TransformType.THIRD_PERSON_RIGHT_HAND
                    || context == ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND;
            if (context == ItemTransforms.TransformType.GUI) {
                Icons.draw(pose, buffers, "lighter");
                return;
            }
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.scale(1, -1, -1);
            pose.translate(0, -1 / 16f, 0);
            model(pose, buffers, light, lit ? 102 : 0, 0);
            if (lit) {
                VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucentEmissive(FLAME));
                pose.translate(Lighter.WICK_X / 16f, Lighter.WICK_Y / 16f, 0);
                pose.scale(1, -1, 1);
                for (int turn = 0; turn < 2; turn++) { // два пересекающихся квадрата
                    flame(pose, out, new Vector3f(0, -0.02f, 0), 0.2f, 0.42f, 0);
                    pose.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(90));
                }
            }
            pose.popPose();
        }
    }

    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private Renderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) renderer = new Renderer();
            return renderer;
        }
    };
}
