package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.Abilities;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Раскрытый купол над десантником. */
public class ChuteLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(TacGear.ID, "textures/armor/paratrooper.png");

    public ChuteLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!(entity instanceof Player player) || entity.isInvisible() || !Abilities.chuteOpen(player)) return;
        MeshRender.emit(Geometry.get("chute", false, PoliceGear::chute), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
    }
}
