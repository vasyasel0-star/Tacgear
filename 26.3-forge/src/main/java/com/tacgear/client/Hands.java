package com.tacgear.client;

import net.minecraft.client.model.geom.PartPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmRig;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import com.tacgear.core.Flags;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Руки персонажа от первого лица: скин и рукав брони. */
final class Hands {
    private Hands() {}

    static final Identifier GEAR = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/gear.png");

    static final Identifier FLAGS = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/flags.png");

    /** Поворот, при котором ось Y модели смотрит вдоль y, а ось Z примерно вдоль z. */
    static Quaternionf basis(Vector3f y, Vector3f z) {
        Vector3f b = new Vector3f(y).normalize();
        Vector3f c = new Vector3f(z).sub(new Vector3f(b).mul(b.dot(z))).normalize();
        Vector3f a = new Vector3f(b).cross(c);
        return new Quaternionf().setFromNormalized(new Matrix3f(a, b, c));
    }

    /** Предмет стоит вдоль axis лицом к камере. */
    static Quaternionf grip(Vector3f at, Vector3f axis) {
        return basis(axis, new Vector3f(at).negate());
    }

    static void mesh(PoseStack pose, Buffers buffers, int light, Identifier texture,
                     String key, Consumer<Mesh> design) {
        MeshRender.emit(Geometry.get(key, false, design), pose,
                buffers.getBuffer(RenderTypes.entityCutout(texture)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    /**
     * Ставит руку так, что кисть оказывается в точке hand, а от плеча к кисти идёт dir.
     * onArm рисует то, что надето поверх (в координатах модели руки).
     */
    static void arm(PoseStack pose, Buffers buffers, int light, AbstractClientPlayer player, int side,
                    Vector3f hand, Vector3f dir, Vector3f back, float thick, Consumer<PoseStack> onArm) {
        arm(pose, buffers, light, player, side, hand, dir, back, thick, 1.5f, onArm);
    }

    /** length растягивает руку вдоль, чтобы при выпадах обрез у плеча не попадал в кадр. */
    static void arm(PoseStack pose, Buffers buffers, int light, AbstractClientPlayer player, int side,
                    Vector3f hand, Vector3f dir, Vector3f back, float thick, float length, Consumer<PoseStack> onArm) {
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getPlayerRenderers().get(player.getSkin().model());
        var model = renderer.getModel();
        boolean right = side < 0; // side как в Designs.arm: -1 правая, 1 левая
        boolean slim = player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        float center = side * (slim ? 0.5f : 1);
        pose.pushPose();
        pose.translate(hand.x, hand.y, hand.z);
        pose.rotate(basis(dir, back));
        pose.scale(thick, thick * length, thick); // предплечье длиннее, чтобы конец руки не попадал в кадр
        pose.translate(-center / 16f, -(10 - 2.1f / length) / 16f, 0); // кисть выступает за hand одинаково
        Buffers.Draw skin = buffers.getBuffer(RenderTypes.entityTranslucent(player.getSkin().body().texturePath()));
        // рукав в 26.3 дочерняя часть руки и рисуется вместе с ней
        part(right ? model.rightArm : model.leftArm, right ? model.rightSleeve : model.leftSleeve, pose, skin, light);
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            mesh(pose, buffers, light, Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + set.id() + ".png"),
                    set.id() + (right ? ":rarm" : ":larm"), m -> Designs.arm(m, set, side));
        }
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TacArmorItem item
                && Flags.has(item.set, side))
            MeshRender.emit(Flags.mesh(item.set, side), pose, buffers.getBuffer(RenderTypes.entityCutout(FLAGS)),
                    light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        if (onArm != null) onArm.accept(pose);
        pose.popPose();
    }

    /** Рука с локтем: скин и рукав натягиваются на {@link ArmRig}, броня сгибается вместе с ними. side как в {@link #arm}. */
    static void bentArm(PoseStack pose, Buffers buffers, int light, AbstractClientPlayer player, int side,
                        ArmRig rig) {
        boolean right = side < 0;
        boolean slim = player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        float center = side * (slim ? 0.5f : 1);
        int width = slim ? 3 : 4;
        Buffers.Draw skin = buffers.getBuffer(RenderTypes.entityTranslucent(player.getSkin().body().texturePath()));
        skin.custom(pose, (p, buffer) -> {
            skinBox(p, buffer, light, rig, width, right ? 40 : 32, right ? 16 : 48, 0);
            skinBox(p, buffer, light, rig, width, right ? 40 : 48, right ? 32 : 48, 0.25f); // рукав
        });
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            float[] d = Geometry.get(set.id() + (right ? ":rarm" : ":larm"), false, m -> Designs.arm(m, set, side));
            Buffers.Draw armor = buffers.getBuffer(RenderTypes.entityCutout(
                    Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + set.id() + ".png")));
            armor.custom(pose, (p, buffer) -> bend(p, buffer, d, rig, center, light));
            if (Flags.has(set, side)) {
                float[] flag = Flags.mesh(set, side);
                Buffers.Draw cloth = buffers.getBuffer(RenderTypes.entityCutout(FLAGS));
                cloth.custom(pose, (p, buffer) -> bend(p, buffer, flag, rig, center, light));
            }
        }
    }

    /** Брусок руки из двух половин по развёртке скина 64x64; (u, v) начало развёртки. */
    private static void skinBox(PoseStack.Pose pose, VertexConsumer buffer, int light, ArmRig rig, int w, int u, int v,
                                float grow) {
        float x = w / 2f + grow, z = 2 + grow;
        float[] ys = {-2 - grow, ArmRig.ELBOW_Y, 10 + grow};
        // четыре боковые грани по кругу: начало, конец, отступ в развёртке, ширина
        float[][] sides = {{-x, z, -x, -z, 0, 4}, {-x, -z, x, -z, 4, w}, {x, -z, x, z, 4 + w, 4}, {x, z, -x, z, 8 + w, w}};
        for (float[] s : sides)
            for (int i = 0; i < 2; i++) {
                float v0 = v + 4 + i * 6, v1 = v0 + 6;
                face(pose, buffer, light,
                        rig.point(s[0], ys[i], s[1]), rig.point(s[2], ys[i], s[3]),
                        rig.point(s[2], ys[i + 1], s[3]), rig.point(s[0], ys[i + 1], s[1]),
                        rig.point(0, (ys[i] + ys[i + 1]) / 2, 0), u + s[4], v0, u + s[4] + s[5], v1);
            }
        for (int e = 0; e < 2; e++) { // торцы: плечо и ладонь
            float y = ys[e * 2], u0 = u + 4 + e * w;
            face(pose, buffer, light, rig.point(-x, y, z), rig.point(x, y, z), rig.point(x, y, -z), rig.point(-x, y, -z),
                    rig.point(0, ys[1], 0), u0, v, u0 + w, v + 4);
        }
    }

    /** Четырёхугольник; нормаль направлена от точки inside. */
    private static void face(PoseStack.Pose pose, VertexConsumer buffer, int light, float[] a, float[] b, float[] c, float[] d,
                             float[] inside, float u0, float v0, float u1, float v1) {
        Vector3f n = new Vector3f(c[0] - a[0], c[1] - a[1], c[2] - a[2])
                .cross(d[0] - b[0], d[1] - b[1], d[2] - b[2]).normalize();
        if (n.dot((a[0] + c[0]) / 2 - inside[0], (a[1] + c[1]) / 2 - inside[1], (a[2] + c[2]) / 2 - inside[2]) < 0)
            n.negate();
        float[] normal = {n.x, n.y, n.z};
        vertex(pose, buffer, a, u0 / 64, v0 / 64, light, normal);
        vertex(pose, buffer, b, u1 / 64, v0 / 64, light, normal);
        vertex(pose, buffer, c, u1 / 64, v1 / 64, light, normal);
        vertex(pose, buffer, d, u0 / 64, v1 / 64, light, normal);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float[] at, float u, float v, int light, float[] n) {
        Vector3f p = pose.pose().transformPosition(at[0], at[1], at[2], new Vector3f());
        Vector3f q = pose.normal().transform(n[0], n[1], n[2], new Vector3f());
        buffer.addVertex(p.x, p.y, p.z).setColor(1f, 1f, 1f, 1f).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(q.x, q.y, q.z);
    }

    private static void bend(PoseStack.Pose pose, VertexConsumer buffer, float[] d, ArmRig rig, float center, int light) {
        for (int i = 0; i < d.length; i += Geometry.STRIDE) {
            float y = d[i + 1] * 16;
            vertex(pose, buffer, rig.point(d[i] * 16 - center, y, d[i + 2] * 16), d[i + 3], d[i + 4],
                    d[i + 8] > 0 ? 0xF000F0 : light, rig.normal(y, d[i + 5], d[i + 6], d[i + 7]));
        }
    }

    /** Часть модели игрока в нулевой позе. Позу меняем и возвращаем внутри отложенной отрисовки. */
    private static void part(ModelPart part, ModelPart sleeve, PoseStack pose, Buffers.Draw draw, int light) {
        draw.custom(pose, (p, buffer) -> {
            PartPose old = part.storePose();
            boolean visible = part.visible, sleeveVisible = sleeve.visible;
            part.loadPose(PartPose.ZERO);
            part.visible = sleeve.visible = true;
            PoseStack stack = new PoseStack();
            stack.last().set(p);
            part.render(stack, buffer, light, OverlayTexture.NO_OVERLAY);
            part.loadPose(old);
            part.visible = visible;
            sleeve.visible = sleeveVisible;
        });
    }
}
