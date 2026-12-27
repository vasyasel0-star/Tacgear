package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Тёплые тела: поверх модели белый светящийся силуэт. Сквозь стены не видно. */
public class ThermalLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public ThermalLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!Thermal.active() || entity == Minecraft.getInstance().player || entity.isInvisible() || entity instanceof ArmorStand) return;
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(Thermal.WHITE)),
                0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.85f);
    }
}
