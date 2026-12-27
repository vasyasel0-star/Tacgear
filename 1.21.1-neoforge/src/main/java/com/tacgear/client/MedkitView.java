package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.MedkitItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmRig;
import com.tacgear.core.GearAnim;
import com.tacgear.core.Geometry;
import com.tacgear.core.Medkit;
import com.tacgear.core.MedkitAnim;
import com.tacgear.core.Mesh;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Рисует сцену лечения от первого лица по кадрам из {@link MedkitAnim}. */
final class MedkitView {
    private MedkitView() {}

    static final ResourceLocation BAG = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/medkit.png");
    static final ResourceLocation ITEMS = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/medkit_items.png");
    private static final ResourceLocation SYRINGE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/syringe.png");

    private static final float IN_BAG = 0.5f;
    /** На сколько ниже держим закрытую аптечку: больше число, ниже рука. */
    private static final float HOLD_DROP = 0.2f;

    static void render(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right, float partial) {
        float t = MedkitItem.USE_TICKS - player.getUseItemRemainingTicks() + partial;
        // в начале лечения рука плавно поднимается из положения «в руке», в конце возвращается в него
        float low = 1 - GearAnim.smooth(t / 8) + GearAnim.smooth((t - 101) / 6);
        pose.pushPose();
        pose.translate(0, -HOLD_DROP * low, 0);
        draw(pose, buffers, light, player, right, t, true);
        pose.popPose();
    }

    /** Аптечка просто в руке: закрытая, стоит на руке так же, как в начале лечения. */
    static void hold(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right, float down) {
        pose.pushPose();
        pose.translate(0, -down - HOLD_DROP, 0);
        draw(pose, buffers, light, player, right, 0, false);
        pose.popPose();
    }

    private static void draw(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                             float t, boolean using) {
        MedkitAnim.Frame f = MedkitAnim.frame(t);

        int mirror = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        ArmRig holder = ArmRig.through(flip(f.leftShoulder, mirror), flip(f.leftElbow, mirror), flip(f.left, mirror));
        holder.thick = MedkitAnim.HOLDER_THICK;
        Hands.bentArm(pose, buffers, light, player, right, holder);
        // правая сгибается и выпрямляется сама: плечо на месте, а кисть ходит за действиями
        if (using) Hands.bentArm(pose, buffers, light, player, -right, new ArmRig(flip(f.rightShoulder, mirror),
                flip(f.right, mirror), flip(new float[]{1, -0.6f, 0}, mirror), 0.58f, 0.56f));

        pose.pushPose();
        pose.translate(right * f.bag[0], f.bag[1], f.bag[2]);
        pose.mulPose(Hands.basis(v(f.bagY, right), v(f.bagZ, right)));
        pose.scale(MedkitAnim.BAG_SCALE, MedkitAnim.BAG_SCALE, MedkitAnim.BAG_SCALE);
        bag(pose, buffers, light, f.lid, f.zip, OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (using && f.syringeVisible) syringe(pose, buffers, light, right, f, t);
        if (f.cap != null) {
            pose.pushPose();
            pose.translate(right * f.cap[0], f.cap[1], f.cap[2]);
            pose.mulPose(Axis.ZP.rotationDegrees(right * f.cap[3]));
            pose.scale(MedkitAnim.SYRINGE_SCALE, MedkitAnim.SYRINGE_SCALE, MedkitAnim.SYRINGE_SCALE);
            cap(pose, buffers, light);
            pose.popPose();
        }
    }

    /** Аптечка целиком в координатах модели. */
    static void bag(PoseStack pose, MultiBufferSource buffers, int light, float lid, float zip, int overlay) {
        part(pose, buffers, light, BAG, "medkit_base", Medkit::base, overlay);
        if (lid > 1) { // в закрытой сумке начинку не видно
            part(pose, buffers, light, ITEMS, "medkit_contents", Medkit::contents, overlay);
            part(pose, buffers, light, BAG, "medkit_straps", Medkit::straps, overlay);
        }
        pose.pushPose();
        pose.translate(0, Medkit.HALF_H / 16f, 0);
        pose.mulPose(Axis.XP.rotationDegrees(lid));
        pose.translate(0, -Medkit.HALF_H / 16f, 0);
        part(pose, buffers, light, BAG, "medkit_lid", Medkit::lid, overlay);
        pose.popPose();
        float[] z = Medkit.zipPoint(zip);
        pose.pushPose();
        pose.translate(z[0] / 16f, z[1] / 16f, z[2] / 16f);
        part(pose, buffers, light, BAG, "medkit_slider", Medkit::slider, overlay);
        pose.popPose();
    }

    private static void syringe(PoseStack pose, MultiBufferSource buffers, int light, int right, MedkitAnim.Frame f, float t) {
        int overlay = OverlayTexture.NO_OVERLAY;
        pose.pushPose();
        pose.translate(right * f.syringe[0], f.syringe[1], f.syringe[2]);
        pose.mulPose(Hands.basis(v(f.axis, right), new Vector3f(0, 0, -1)));
        // в кармашке шприц маленький, вынутый плавно доходит до размера в руке
        float s = f.syringeInBag ? MedkitAnim.BAG_SCALE * IN_BAG
                : Mth.lerp(GearAnim.smooth((t - 34) / 5), MedkitAnim.BAG_SCALE * IN_BAG, MedkitAnim.SYRINGE_SCALE);
        pose.scale(s, s, s);
        part(pose, buffers, light, SYRINGE, "syringe", Medkit::syringe, overlay);
        float seal = 1.3f - 3.6f * f.push; // уплотнитель идёт от середины к игле
        pose.pushPose();
        pose.translate(0, seal / 16f, 0);
        part(pose, buffers, light, SYRINGE, "syringe_plunger", Medkit::plunger, overlay);
        pose.scale(1, Math.max(0.05f, seal + 2.55f), 1);
        part(pose, buffers, light, SYRINGE, "syringe_liquid", Medkit::liquid, overlay);
        pose.popPose();
        if (f.capOn) part(pose, buffers, light, SYRINGE, "syringe_cap", Medkit::cap, overlay);
        MeshRender.emit(Geometry.get("syringe_barrel", true, Medkit::barrel), pose,
                buffers.getBuffer(RenderType.entityTranslucent(SYRINGE)), light, overlay, 1, 1, 1, 1);
        pose.popPose();
    }

    private static void part(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation texture,
                             String key, Consumer<Mesh> design, int overlay) {
        MeshRender.emit(Geometry.get(key, false, design), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay, 1, 1, 1, 1);
    }

    private static float[] flip(float[] a, int mirror) {
        return new float[]{mirror * a[0], a[1], a[2]};
    }

    /** Колпачок в координатах модели, центр в начале координат. */
    static void cap(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.translate(0, 5 / 16f, 0);
        part(pose, buffers, light, SYRINGE, "syringe_cap", Medkit::cap, OverlayTexture.NO_OVERLAY);
    }

    private static Vector3f v(float[] a, int side) {
        return new Vector3f(side * a[0], a[1], a[2]);
    }
}
