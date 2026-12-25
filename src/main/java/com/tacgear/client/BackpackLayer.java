package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Рюкзак из слота Curios: прижимается к нагруднику и берёт его камуфляж. */
public class BackpackLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public BackpackLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!(entity instanceof Player) || entity.isInvisible() || !Curios.wearsBackpack(entity)) return;

        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        float back;
        String camo = "forest";
        if (chest.getItem() instanceof TacArmorItem item) {
            back = Designs.backDepth(item.set);
            camo = item.set.id();
        } else {
            back = chest.isEmpty() ? 2.1f : 3.1f;
        }
        float depth = back;
        float[] data = Geometry.get("pack:" + depth, false, m -> Designs.pack(m, depth));
        ResourceLocation texture = new ResourceLocation(TacGear.ID, "textures/armor/" + camo + ".png");

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        MeshRender.emit(data, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
        if (Thermal.active() && entity != Minecraft.getInstance().player) {
            MeshRender.emit(data, pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(Thermal.WHITE)),
                    0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.8f);
        }
        pose.popPose();
    }
}
