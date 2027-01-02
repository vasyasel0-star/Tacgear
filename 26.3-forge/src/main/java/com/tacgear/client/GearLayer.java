package com.tacgear.client;

import com.tacgear.core.ArmorSet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.Abilities;
import com.tacgear.Back;
import com.tacgear.BackpackItem;
import com.tacgear.ParachuteItem;
import com.tacgear.TacArmorItem;
import com.tacgear.TacGear;
import com.tacgear.core.Designs;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Рюкзак или ранец из слота спины и раскрытый купол. */
final class GearLayer<M extends HumanoidModel<AvatarRenderState>> extends RenderLayer<AvatarRenderState, M> {
    GearLayer(RenderLayerParent<AvatarRenderState, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || !(level.getEntity(state.id) instanceof Player player)) return;
        ItemStack bag = Back.get(player);
        if (!bag.isEmpty()) {
            float depth = state.chestEquipment.getItem() instanceof TacArmorItem item ? Designs.backDepth(item.set)
                    : state.chestEquipment.isEmpty() ? 2.1f : 3.1f;
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            if (bag.getItem() instanceof ParachuteItem) {
                pose.translate(0, 0, (depth - 3) / 16f);
                draw(pose, out, light, Geometry.get("chutepack", false, Designs::chutePack), chute(bag));
            } else {
                int shape = BackpackItem.shape(bag);
                float[] data = Geometry.get("pack:" + depth + ":" + shape, false, m -> Designs.pack(m, depth, shape));
                draw(pose, out, light, data,
                        Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + BackpackItem.camo(bag) + ".png"));
                if (Thermal.active() && player != Minecraft.getInstance().player)
                    out.submitCustomGeometry(pose, RenderTypes.entityTranslucentEmissive(Thermal.WHITE), (p, buffer) ->
                            MeshRender.emit(data, p, buffer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, 0.8f));
                if (state.chestEquipment.getItem() instanceof TacArmorItem item && item.set.chest == ArmorSet.Chest.GHILLIE)
                    draw(pose, out, light, Geometry.get("cover:" + depth, false, m -> Designs.packCover(m, depth)),
                            Identifier.fromNamespaceAndPath(TacGear.ID, "textures/armor/" + item.set.id() + ".png"));
            }
            pose.popPose();
        }
        if (Abilities.chuteOpen(player)) {
            draw(pose, out, light, Geometry.get("chute", false, PoliceGear::chute), chute(bag));
            draw(pose, out, light, Geometry.get("slider", false, PoliceGear::slider), chute(bag));
        }
    }

    private static Identifier chute(ItemStack stack) {
        return Identifier.fromNamespaceAndPath(TacGear.ID, "textures/chute/" + ParachuteItem.style(stack) + ".png");
    }

    private static void draw(PoseStack pose, SubmitNodeCollector out, int light, float[] data, Identifier texture) {
        out.submitCustomGeometry(pose, RenderTypes.entityCutout(texture), (p, buffer) ->
                MeshRender.emit(data, p, buffer, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1));
    }
}
