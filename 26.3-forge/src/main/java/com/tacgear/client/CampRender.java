package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacGear;
import com.tacgear.core.Camp;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import com.tacgear.core.ShovelAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Отрисовка лопаты, рации, котелка и палатки. */
public final class CampRender {
    private CampRender() {}

    private static final Identifier TOOLS = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/tools.png");
    private static final Identifier CAMP = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/camp.png");

    private static void mesh(PoseStack pose, Buffers buffers, int light, int overlay, String name) {
        Consumer<Mesh> design = switch (name) {
            case "shovel" -> Camp::shovel;
            case "radio" -> Camp::radio;
            case "kazanok" -> Camp::kazanok;
            default -> Camp::tent;
        };
        Identifier texture = name.equals("shovel") || name.equals("radio") ? TOOLS : CAMP;
        MeshRender.emit(Geometry.get("camp_" + name, false, design), pose,
                buffers.getBuffer(RenderTypes.entityCutout(texture)), light, overlay, 1, 1, 1, 1);
    }

    /** Где на черенке лежит кулак (пиксели модели). */
    private static final float GRIP = 11;

    /** Лопата, рация, котелок и палатка как предмет в руке, на земле и в рамке. */
    static void item(PoseStack pose, Buffers buffers, int light, String name, float wrist) {
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        pose.scale(1, -1, -1);
        // модели блоков стоят на y = 0, поднимаем их середину в центр
        if (name.equals("tent")) pose.scale(0.4f, 0.4f, 0.4f);
        if (name.equals("tent") || name.equals("kazanok")) pose.translate(0, 10 / 16f, 0);
        if (wrist != 0) { // поворачиваем вокруг точки хвата, а не вокруг середины лопаты
            pose.translate(0, GRIP / 16f, 0);
            pose.rotateDegrees(com.mojang.math.Axis.ZP, -wrist);
            pose.translate(0, -GRIP / 16f, 0);
        }
        mesh(pose, buffers, light, OverlayTexture.NO_OVERLAY, name);
        pose.popPose();
    }

    // ---------- лопата от первого лица ----------

    private static float digging;
    private static long last;

    static void shovelHand(PoseStack pose, Buffers buffers, int light, LocalPlayer player, int right,
                           float partial) {
        boolean dig = ShovelMotion.digs(player);
        long now = System.nanoTime();
        float seconds = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        digging = Mth.clamp(digging + (dig ? seconds : -seconds) * 5, 0, 1);

        float strike = ShovelMotion.strike(player, partial);
        float[] v;
        float support = 0; // насколько вторая рука взялась за черенок
        if (strike >= 0) {
            v = ShovelAnim.strike(ShovelMotion.variant(player), strike);
            support = ShovelAnim.support(ShovelMotion.variant(player), strike);
            digging = 0;
        } else {
            support = digging;
            float[] d = ShovelAnim.dig(ShovelMotion.digCycle(player, partial));
            v = new float[7];
            for (int i = 0; i < 7; i++) v[i] = Mth.lerp(support, ShovelAnim.REST[i], d[i]);
        }

        float breath = Mth.sin((player.tickCount + partial) * 0.08f) * 0.004f;
        float down = (1 - ShovelMotion.ready(player, partial)) * 0.6f;
        Vector3f hand = new Vector3f(right * v[0], v[1] + breath - down, v[2]);
        Vector3f d = new Vector3f(right * v[3], v[4], v[5]).normalize();
        float scale = 0.044f;
        // пока бьём двумя руками, локти прижаты: руки идут от тела, а не из углов экрана
        float tuck = strike >= 0 && player.getOffhandItem().isEmpty() ? support : 0;
        Vector3f reach = new Vector3f(-right * 0.35f, 0.55f, -0.75f)
                .lerp(new Vector3f(-right * 0.12f, 0.5f, -0.86f), tuck);
        Hands.arm(pose, buffers, light, player, -right, hand, reach,
                new Vector3f(right * 0.6f, -0.2f, -1), 0.6f, 1.5f + 0.7f * tuck, null);
        if (player.getOffhandItem().isEmpty() && support > 0.01f) {
            Vector3f other = new Vector3f(d).mul(9.5f * scale).add(hand);
            Vector3f low = new Vector3f(-right * 0.45f, -0.95f, -0.6f);
            Vector3f grasp = strike < 0 ? new Vector3f(right * 0.7f, 0.5f, -0.5f)
                    : ShovelMotion.variant(player) == 0 ? new Vector3f(right * 0.25f, 0.5f, -0.83f)
                    : new Vector3f(right * 0.15f, 0.75f, -0.65f);
            // черенок проходит через конец кулака, а не сквозь предплечье
            other.sub(new Vector3f(grasp).normalize().mul(0.03f));
            Hands.arm(pose, buffers, light, player, right, low.lerp(other, support), grasp,
                    new Vector3f(-right * 0.6f, -0.2f, -1), 0.6f, 2.2f, null);
        }
        Vector3f middle = new Vector3f(d).mul(16.5f * scale).add(hand);
        Quaternionf turn = Hands.basis(new Vector3f(d).negate(), new Vector3f(0, -0.45f, 1));
        pose.pushPose();
        pose.translate(middle.x, middle.y, middle.z);
        pose.rotate(turn);
        pose.rotateDegrees(com.mojang.math.Axis.YP, right * v[6]);
        pose.scale(scale * 16, scale * 16, scale * 16);
        mesh(pose, buffers, light, OverlayTexture.NO_OVERLAY, "shovel");
        pose.popPose();
    }
}
