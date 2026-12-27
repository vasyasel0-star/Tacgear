package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tacgear.Abilities;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** Раскрытые купола. Рисуются в мире, а не слоем игрока: видны от первого лица и когда сам игрок вне кадра. */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ChuteLayer {
    private ChuteLayer() {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (Player player : mc.level.players()) {
            if (player.isInvisible() || !Abilities.chuteOpen(player)) continue;
            if (player == mc.player && mc.options.getCameraType().isFirstPerson()
                    && !com.tacgear.Settings.CHUTE_FIRST_PERSON.get()) continue;
            RenderType type = RenderType.entityCutoutNoCull(ParachuteRender.texture(com.tacgear.Back.get(player)));
            Vec3 at = player.getPosition(partial);
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            // те же преобразования, что у модели игрока: начало координат у шеи
            pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot)));
            pose.scale(-0.9375f, -0.9375f, 0.9375f);
            pose.translate(0, -1.501, 0);
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at.x, at.y + 2, at.z));
            VertexConsumer out = buffers.getBuffer(type);
            boolean own = player == mc.player && mc.options.getCameraType().isFirstPerson();
            MeshRender.emit(own ? (ChuteHands.holding(mc.player) ? Geometry.get("chute_fp_cloth", false, PoliceGear::cloth)
                            : Geometry.get("chute_fp", false, PoliceGear::canopy)) : Geometry.get("chute", false, PoliceGear::chute),
                    pose, out, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            // от первого лица слайдер закрывал бы обзор
            if (player != mc.player || !mc.options.getCameraType().isFirstPerson())
                MeshRender.emit(Geometry.get("slider", false, PoliceGear::slider), pose, out, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            pose.popPose();
            buffers.endBatch(type);
        }
    }
}
