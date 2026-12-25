package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.function.Consumer;

/** Руки персонажа от первого лица: скин и рукав брони. */
final class Hands {
    private Hands() {}

    static final ResourceLocation GEAR = new ResourceLocation(TacGear.ID, "textures/misc/gear.png");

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

    static void mesh(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation texture,
                     String key, Consumer<Mesh> design) {
        MeshRender.emit(Geometry.get(key, false, design), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }

    /**
     * Ставит руку так, что кисть оказывается в точке hand, а от плеча к кисти идёт dir.
     * onArm рисует то, что надето поверх (в координатах модели руки).
     */
    static void arm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, int side,
                    Vector3f hand, Vector3f dir, Vector3f back, float thick, Consumer<PoseStack> onArm) {
        arm(pose, buffers, light, player, side, hand, dir, back, thick, 1.5f, onArm);
    }

    /** length растягивает руку вдоль, чтобы при выпадах обрез у плеча не попадал в кадр. */
    static void arm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, int side,
                    Vector3f hand, Vector3f dir, Vector3f back, float thick, float length, Consumer<PoseStack> onArm) {
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<AbstractClientPlayer>getRenderer(player);
        PlayerModel<AbstractClientPlayer> model = renderer.getModel();
        boolean right = side < 0; // side как в Designs.arm: -1 правая, 1 левая
        boolean slim = player.getModelName().equals("slim");
        float center = side * (slim ? 0.5f : 1);
        pose.pushPose();
        pose.translate(hand.x, hand.y, hand.z);
        pose.mulPose(basis(dir, back));
        pose.scale(thick, thick * length, thick); // предплечье длиннее, чтобы конец руки не попадал в кадр
        pose.translate(-center / 16f, -(10 - 2.1f / length) / 16f, 0); // кисть выступает за hand одинаково
        VertexConsumer skin = buffers.getBuffer(RenderType.entityTranslucent(player.getSkinTextureLocation()));
        part(right ? model.rightArm : model.leftArm, pose, skin, light);
        part(right ? model.rightSleeve : model.leftSleeve, pose, skin, light);
        if (player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TacArmorItem item) {
            ArmorSet set = item.set;
            mesh(pose, buffers, light, new ResourceLocation(TacGear.ID, "textures/armor/" + set.id() + ".png"),
                    set.id() + (right ? ":rarm" : ":larm"), m -> Designs.arm(m, set, side));
        }
        if (onArm != null) onArm.accept(pose);
        pose.popPose();
    }

    private static void part(ModelPart part, PoseStack pose, VertexConsumer buffer, int light) {
        PartPose old = part.storePose();
        boolean visible = part.visible;
        part.loadPose(PartPose.ZERO);
        part.visible = true;
        part.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        part.loadPose(old);
        part.visible = visible;
    }
    private static void part(ModelPart part, PoseStack pose, VertexConsumer buffer, int light) {
        PartPose old = part.storePose();
        boolean visible = part.visible;
        part.loadPose(PartPose.ZERO);
        part.visible = true;
        part.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        part.loadPose(old);
        part.visible = visible;
    }
}
