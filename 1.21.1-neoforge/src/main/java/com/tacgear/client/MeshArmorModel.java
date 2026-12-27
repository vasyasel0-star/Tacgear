package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import com.tacgear.core.Flags;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Consumer;

/** Отрисовка брони. */
public class MeshArmorModel extends HumanoidModel<LivingEntity> {
    private final ArmorSet set;
    private final EquipmentSlot slot;
    private final ResourceLocation texture;
    /** 0 = очки/ПНВ подняты, 1 = опущены на глаза. */
    public float gear;
    /** Фонарь на шлеме включён. */
    public boolean lamp;
    /** Носитель светится в тепловизоре. */
    public boolean hot;
    /** Надет рюкзак: снаряжение на спине под ним не рисуется. */
    public boolean backpack;
    /** Надет шлем того же комплекта: от маски тянется шланг. */
    public boolean masked;
    /** Носитель далеко: рисуется упрощённая форма. */
    public boolean far;

    private MeshArmorModel(ModelPart root, ArmorSet set, EquipmentSlot slot) {
        super(root);
        this.set = set;
        this.slot = slot;
        this.texture = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + set.id() + ".png");
    }

    public static MeshArmorModel create(ArmorSet set, EquipmentSlot slot) {
        return new MeshArmorModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR), set, slot);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int color) {
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, b = (color & 255) / 255f,
                a = (color >>> 24) / 255f;
        pose.pushPose();
        if (young) {
            pose.translate(0, 0.75, 0);
            pose.scale(0.5f, 0.5f, 0.5f);
        }
        parts(pose, buffer, false, light, overlay, r, g, b, a);
        if (slot == EquipmentSlot.HEAD && Geometry.get(set.id() + ":head", true, m -> Designs.head(m, set)).length > 0) {
            VertexConsumer glass = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(Shaders.active() ? RenderType.entityCutoutNoCull(Shaders.glass(set.id()))
                            : RenderType.entityTranslucent(texture));
            parts(pose, glass, true, light, overlay, r, g, b, a);
        }
        if (slot == EquipmentSlot.CHEST) flags(pose, light, overlay, r, g, b, a);
        if (hot) {
            VertexConsumer white = Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityTranslucentEmissive(Thermal.WHITE));
            parts(pose, white, false, 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.8f);
        }
        pose.popPose();
    }

    /** Флаги на рукавах рисуются отдельной текстурой после самой формы. */
    private void flags(PoseStack pose, int light, int overlay, float r, float g, float b, float a) {
        for (int side = -1; side <= 1; side += 2) {
            ModelPart arm = side < 0 ? rightArm : leftArm;
            if (!arm.visible || !Flags.has(set, side)) continue;
            pose.pushPose();
            arm.translateAndRotate(pose);
            MeshRender.emit(Flags.mesh(set, side), pose, Minecraft.getInstance().renderBuffers().bufferSource()
                    .getBuffer(RenderType.entityCutoutNoCull(Hands.FLAGS)), light, overlay, r, g, b, a);
            pose.popPose();
        }
    }

    private void parts(PoseStack pose, VertexConsumer buffer, boolean glass, int light, int overlay,
                       float r, float g, float b, float a) {
        Pass p = new Pass(pose, buffer, glass, light, overlay, r, g, b, a);
        switch (slot) {
            case HEAD -> {
                p.draw(head, "head", m -> Designs.head(m, set));
                if (Designs.hasThermal(set) && head.visible) drawGear(p);
                if (Designs.hasLamp(set)) {
                    boolean on = lamp;
                    p.draw(head, on ? "lamp_on" : "lamp", m -> Designs.lamp(m, set, on));
                }
            }
            case CHEST -> {
                p.draw(body, "body", m -> Designs.body(m, set));
                if (!backpack) p.draw(body, "back", m -> Designs.back(m, set));
                p.draw(rightArm, "rarm", m -> Designs.arm(m, set, -1));
                p.draw(leftArm, "larm", m -> Designs.arm(m, set, 1));
                if (masked && body.visible && Designs.hasHose(set)) drawHose(p);
            }
            case LEGS -> {
                p.draw(body, "hips", Designs::hips);
                p.draw(rightLeg, "rleg", m -> Designs.legging(m, set, -1));
                p.draw(leftLeg, "lleg", m -> Designs.legging(m, set, 1));
            }
            case FEET -> {
                p.draw(rightLeg, "boot", m -> Designs.boot(m, set));
                p.draw(leftLeg, "boot", m -> Designs.boot(m, set));
            }
            default -> { }
        }
    }

    private void drawHose(Pass p) {
        float[] data = Geometry.once(m -> Designs.hose(m, set, this::headToBody));
        p.pose.pushPose();
        body.translateAndRotate(p.pose);
        MeshRender.emit(data, p.pose, p.buffer, p.light, p.overlay, p.r, p.g, p.b, p.a);
        p.pose.popPose();
    }

    /** Точка на голове в координатах туловища (в пикселях модели). */
    private float[] headToBody(float[] point) {
        org.joml.Vector3f v = new org.joml.Vector3f(point[0], point[1], point[2])
                .rotateX(head.xRot).rotateY(head.yRot).rotateZ(head.zRot)
                .add(head.x - body.x, head.y - body.y, head.z - body.z)
                .rotateZ(-body.zRot).rotateY(-body.yRot).rotateX(-body.xRot);
        return new float[]{v.x, v.y, v.z};
    }

    /** Подвижные очки/ПНВ. */
    private void drawGear(Pass p) {
        PoseStack pose = p.pose;
        float t = gear * gear * (3 - 2 * gear);
        pose.pushPose();
        head.translateAndRotate(pose);
        if (set.head == ArmorSet.Head.NVG) {
            float swing = 1.5f * Mth.sin(t * Mth.PI);
            pose.translate(0, 5f * t / 16f, (1.4f * t - swing) / 16f);
            pose.translate(0, -8.87f / 16f, -6.38f / 16f);
            pose.mulPose(Axis.XP.rotationDegrees(-25 * (1 - t)));
            pose.translate(0, 8.87f / 16f, 6.38f / 16f);
        } else {
            float shift = set == ArmorSet.URBAN ? -3f * (1 - t) : 3f * t;
            pose.translate(0, shift / 16f, 0);
        }
        p.emit("gear", m -> Designs.gear(m, set));
        pose.popPose();
    }

    private final class Pass {
        final PoseStack pose;
        final VertexConsumer buffer;
        final boolean glass;
        final int light, overlay;
        final float r, g, b, a;

        Pass(PoseStack pose, VertexConsumer buffer, boolean glass, int light, int overlay, float r, float g, float b, float a) {
            this.pose = pose; this.buffer = buffer; this.glass = glass; this.light = light; this.overlay = overlay;
            this.r = r; this.g = g; this.b = b; this.a = a;
        }

        void emit(String name, Consumer<Mesh> design) {
            float[] data = Geometry.get(set.id() + ":" + name, glass, far, design);
            if (data.length == 0) return;
            if (glass && Shaders.active()) Shaders.emit(set.id(), data, pose, buffer, light, overlay);
            else MeshRender.emit(data, pose, buffer, light, overlay, r, g, b, a);
        }

        void draw(ModelPart part, String name, Consumer<Mesh> design) {
            if (!part.visible) return;
            pose.pushPose();
            part.translateAndRotate(pose);
            emit(name, design);
            pose.popPose();
        }
    }
}
