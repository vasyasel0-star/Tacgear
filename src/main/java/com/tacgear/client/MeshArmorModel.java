package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.function.Consumer;

/** Единственный класс отрисовки, зависящий от версии Minecraft. */
public class MeshArmorModel extends HumanoidModel<LivingEntity> {
    private final ArmorSet set;
    private final EquipmentSlot slot;
    public boolean goggles = true;
    private boolean glassPass;

    private MeshArmorModel(ModelPart root, ArmorSet set, EquipmentSlot slot) {
        super(root);
        this.set = set;
        this.slot = slot;
    }

    public static MeshArmorModel create(ArmorSet set, EquipmentSlot slot) {
        return new MeshArmorModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR), set, slot);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        pose.pushPose();
        if (young) {
            pose.translate(0, 0.75, 0);
            pose.scale(0.5f, 0.5f, 0.5f);
        }
        glassPass = false;
        parts(pose, buffer, light, overlay, r, g, b, a);
        if (slot == EquipmentSlot.HEAD) {
            glassPass = true;
            var type = RenderType.entityTranslucent(new ResourceLocation(TacGear.ID, "textures/armor/" + set.id() + ".png"));
            parts(pose, Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(type), light, overlay, r, g, b, a);
        }
        pose.popPose();
    }

    private void parts(PoseStack pose, VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) {
        switch (slot) {
            case HEAD -> draw(head, m -> Designs.head(m, set), pose, buffer, light, overlay, r, g, b, a);
            case CHEST -> {
                draw(body, m -> Designs.body(m, set), pose, buffer, light, overlay, r, g, b, a);
                draw(rightArm, m -> Designs.arm(m, set, -1), pose, buffer, light, overlay, r, g, b, a);
                draw(leftArm, m -> Designs.arm(m, set, 1), pose, buffer, light, overlay, r, g, b, a);
            }
            case LEGS -> {
                draw(body, m -> m.tube(0, 0, 9.5f, 12.3f, 4.35f, 2.4f, 4.35f, 2.4f, 6, Mesh.Paint.DARK), pose, buffer, light, overlay, r, g, b, a);
                draw(rightLeg, m -> Designs.legging(m, set, -1), pose, buffer, light, overlay, r, g, b, a);
                draw(leftLeg, m -> Designs.legging(m, set, 1), pose, buffer, light, overlay, r, g, b, a);
            }
            case FEET -> {
                draw(rightLeg, m -> Designs.boot(m, set), pose, buffer, light, overlay, r, g, b, a);
                draw(leftLeg, m -> Designs.boot(m, set), pose, buffer, light, overlay, r, g, b, a);
            }
            default -> { }
        }
    }

    private void draw(ModelPart part, Consumer<Mesh> design, PoseStack pose, VertexConsumer buffer,
                      int light, int overlay, float r, float g, float b, float a) {
        if (!part.visible) return;
        pose.pushPose();
        part.translateAndRotate(pose);
        Matrix4f matrix = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        Mesh mesh = new Mesh((x, y, z, u, v, nx, ny, nz, glow) ->
                buffer.vertex(matrix, x / 16f, y / 16f, z / 16f)
                        .color(r, g, b, a)
                        .uv(u, v)
                        .overlayCoords(overlay)
                        .uv2(glow ? 0xF000F0 : light)
                        .normal(normal, nx, ny, nz)
                        .endVertex());
        mesh.goggles = goggles;
        mesh.glassPass = glassPass;
        design.accept(mesh);
        pose.popPose();
    }
}
