package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.Back;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import com.tacgear.core.Flags;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.function.Consumer;

/** 3D-броня на игроках, мобах и стойках. */
final class ArmorLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
    ArmorLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    private record Pass(PoseStack pose, SubmitNodeCollector out, int light, ArmorSet set, boolean far, boolean hot) {
        Identifier texture() {
            return Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + set.id() + ".png");
        }

        void draw(ModelPart part, String name, Consumer<Mesh> design) {
            if (!part.visible) return;
            pose.pushPose();
            part.translateAndRotate(pose);
            here(name, design);
            pose.popPose();
        }

        void here(String name, Consumer<Mesh> design) {
            float[] solid = Geometry.get(set.id() + ":" + name, false, far, design);
            emit(solid, RenderTypes.entityCutout(texture()));
            float[] glass = Geometry.get(set.id() + ":" + name, true, far, design);
            if (glass.length > 0) {
                if (Shaders.active())
                    Shaders.emit(set.id(), glass, pose, new Buffers(out).getBuffer(
                            RenderTypes.entityCutout(Shaders.glass(set.id()))), light, OverlayTexture.NO_OVERLAY);
                else emit(glass, RenderTypes.entityTranslucent(texture()));
            }
            if (hot && solid.length > 0)
                MeshRender.emit(solid, pose, new Buffers(out).getBuffer(
                        RenderTypes.entityTranslucentEmissive(Thermal.WHITE)), 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.8f);
        }

        void emit(float[] data, RenderType type) {
            MeshRender.emit(data, pose, new Buffers(out).getBuffer(type), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        }
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, S state, float yRot, float xRot) {
        M m = getParentModel();
        LivingEntity entity = ClientEvents.entityFor(state);
        boolean far = state.distanceToCameraSq > 576;
        boolean hot = Thermal.active() && entity != null && entity != Minecraft.getInstance().player;

        if (state.headEquipment.getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            Pass p = new Pass(pose, out, light, set, far, hot);
            p.draw(m.head, "head", g -> Designs.head(g, set));
            if (Designs.hasThermal(set) && m.head.visible)
                gear(p, m.head, entity == null ? 0 : GoggleState.progress(entity));
            if (Designs.hasLamp(set)) {
                boolean on = TacArmorItem.lampOn(state.headEquipment);
                p.draw(m.head, on ? "lamp_on" : "lamp", g -> Designs.lamp(g, set, on));
            }
        }
        if (state.chestEquipment.getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            Pass p = new Pass(pose, out, light, set, far, hot);
            boolean backpack = entity instanceof Player wearer && !Back.get(wearer).isEmpty();
            p.draw(m.body, "body", g -> Designs.body(g, set));
            if (!backpack) p.draw(m.body, "back", g -> Designs.back(g, set));
            p.draw(m.rightArm, "rarm", g -> Designs.arm(g, set, -1));
            p.draw(m.leftArm, "larm", g -> Designs.arm(g, set, 1));
            if (m.body.visible && Designs.hasHose(set)
                    && state.headEquipment.getItem() instanceof TacArmorItem helmet && helmet.set == set) {
                float[] hose = Geometry.once(g -> Designs.hose(g, set, point -> headToBody(m, point)));
                pose.pushPose();
                m.body.translateAndRotate(pose);
                p.emit(hose, RenderTypes.entityCutout(p.texture()));
                pose.popPose();
            }
            for (int side = -1; side <= 1; side += 2) {
                ModelPart arm = side < 0 ? m.rightArm : m.leftArm;
                if (!arm.visible || !Flags.has(set, side)) continue;
                pose.pushPose();
                arm.translateAndRotate(pose);
                p.emit(Flags.mesh(set, side), RenderTypes.entityCutout(Hands.FLAGS));
                pose.popPose();
            }
        }
        if (state.legsEquipment.getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            Pass p = new Pass(pose, out, light, set, far, hot);
            p.draw(m.body, "hips", Designs::hips);
            p.draw(m.rightLeg, "rleg", g -> Designs.legging(g, set, -1));
            p.draw(m.leftLeg, "lleg", g -> Designs.legging(g, set, 1));
        }
        if (state.feetEquipment.getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            Pass p = new Pass(pose, out, light, set, far, hot);
            p.draw(m.rightLeg, "boot", g -> Designs.boot(g, set));
            p.draw(m.leftLeg, "boot", g -> Designs.boot(g, set));
        }
    }

    /** Подвижные очки/ПНВ. */
    private static void gear(Pass p, ModelPart head, float progress) {
        ArmorSet set = p.set();
        PoseStack pose = p.pose();
        float t = progress * progress * (3 - 2 * progress);
        pose.pushPose();
        head.translateAndRotate(pose);
        if (set.head == ArmorSet.Head.NVG) {
            float swing = 1.5f * (float) Math.sin(t * Math.PI);
            pose.translate(0, 5f * t / 16f, (1.4f * t - swing) / 16f);
            pose.translate(0, -8.87f / 16f, -6.38f / 16f);
            pose.rotateDegrees(Axis.XP, -25 * (1 - t));
            pose.translate(0, 8.87f / 16f, 6.38f / 16f);
        } else {
            float shift = set == ArmorSet.URBAN ? -3f * (1 - t) : 3f * t;
            pose.translate(0, shift / 16f, 0);
        }
        p.here("gear", g -> Designs.gear(g, set));
        pose.popPose();
    }

    /** Точка на голове в координатах туловища (в пикселях модели). */
    private static float[] headToBody(HumanoidModel<?> m, float[] point) {
        org.joml.Vector3f v = new org.joml.Vector3f(point[0], point[1], point[2])
                .rotateX(m.head.xRot).rotateY(m.head.yRot).rotateZ(m.head.zRot)
                .add(m.head.x - m.body.x, m.head.y - m.body.y, m.head.z - m.body.z)
                .rotateZ(-m.body.zRot).rotateY(-m.body.yRot).rotateX(-m.body.xRot);
        return new float[]{v.x, v.y, v.z};
    }
}
