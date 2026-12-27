package com.tacgear.client;

import com.tacgear.BackpackItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.ArmorSet;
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

/** Рюкзак из слота спины: прижимается к нагруднику и носит выбранный стиль. */
public class BackpackLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public BackpackLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        if (!(entity instanceof Player player) || entity.isInvisible()) return;
        ItemStack bag = com.tacgear.Back.get(player);
        if (bag.isEmpty()) return;

        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        float depth = chest.getItem() instanceof TacArmorItem item ? Designs.backDepth(item.set)
                : chest.isEmpty() ? 2.1f : 3.1f;
        if (bag.getItem() instanceof com.tacgear.ParachuteItem) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            pose.translate(0, 0, (depth - 3) / 16f);
            MeshRender.emit(ParachuteRender.pack(), pose, buffers.getBuffer(RenderType.entityCutoutNoCull(ParachuteRender.texture(bag))),
                    light, LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
            pose.popPose();
            return;
        }
        float[] data = BackpackRender.mesh(depth, BackpackItem.shape(bag));
        ResourceLocation texture = BackpackRender.texture(bag);

        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        MeshRender.emit(data, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
        if (Thermal.active() && entity != Minecraft.getInstance().player) {
            MeshRender.emit(data, pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(Thermal.WHITE)),
                    0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.8f);
        }
        if (chest.getItem() instanceof TacArmorItem item && item.set.chest == ArmorSet.Chest.GHILLIE) {
            float[] cover = Geometry.get("cover:" + depth, false, m -> Designs.packCover(m, depth));
            MeshRender.emit(cover, pose, buffers.getBuffer(RenderType.entityCutoutNoCull(
                            ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + item.set.id() + ".png"))), light,
                    LivingEntityRenderer.getOverlayCoords(entity, 0), 1, 1, 1, 1);
        }
        pose.popPose();
    }
}
