package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Тёплые тела: поверх модели белый светящийся силуэт. Сквозь стены не видно. */
final class ThermalLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    ThermalLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, S state, float yRot, float xRot) {
        if (!Thermal.active() || state.isInvisible) return;
        var entity = ClientEvents.entityFor(state);
        if (entity != null && entity == net.minecraft.client.Minecraft.getInstance().player) return;
        if (state instanceof net.minecraft.client.renderer.entity.state.ArmorStandRenderState) return;
        out.submitModel(getParentModel(), state, pose, RenderTypes.entityTranslucentEmissive(Thermal.WHITE),
                0xF000F0, OverlayTexture.NO_OVERLAY, 0xD9FFFFFF, null, 0);
    }
}
