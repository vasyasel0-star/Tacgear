package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacgear.MedkitItem;
import com.tacgear.TacGear;
import com.tacgear.core.MedkitAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.tick;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Сорванные колпачки от шприцев: падают в мире и немного лежат на земле. Только картинка, не предмет. */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class DroppedCaps {
    private DroppedCaps() {}

    private static final int LIFE = 600, LIMIT = 40; // 30 секунд
    private static final float SCALE = 0.3f;

    private static final class Cap {
        Vec3 at, old, speed;
        float yaw;
        int age;
        boolean lying;
    }

    private static final List<Cap> CAPS = new ArrayList<>();
    private static Level world;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world) {
            world = mc.level;
            CAPS.clear();
        }
        if (world == null || mc.player == null || mc.isPaused()) return;
        for (AbstractClientPlayer p : mc.level.players())
            if (p.isUsingItem() && p.getUseItem().getItem() instanceof MedkitItem && p.getTicksUsingItem() == MedkitAnim.S_CAP)
                drop(p);
        CAPS.removeIf(c -> ++c.age > LIFE);
        for (Cap c : CAPS) {
            c.old = c.at;
            if (c.lying) continue;
            c.speed = c.speed.add(0, -0.04, 0).scale(0.96);
            Vec3 next = c.at.add(c.speed);
            BlockHitResult hit = world.clip(new ClipContext(c.at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() == HitResult.Type.MISS) {
                c.at = next;
                c.yaw += 37;
            } else {
                Vec3 out = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
                c.at = hit.getLocation().add(out.scale(0.02));
                c.lying = out.y > 0;
                c.speed = Vec3.ZERO;
            }
        }
    }

    private static void drop(AbstractClientPlayer p) {
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), side = new Vec3(-forward.z, 0, forward.x);
        Cap c = new Cap();
        c.at = c.old = p.getEyePosition().add(forward.scale(0.4)).add(side.scale(0.1)).add(0, -0.4, 0);
        c.speed = p.getDeltaMovement().multiply(1, 0, 1).add(forward.scale(0.05)).add(side.scale(0.04)).add(0, 0.08, 0);
        c.yaw = p.getRandom().nextFloat() * 360;
        if (CAPS.size() >= LIMIT) CAPS.remove(0);
        CAPS.add(c);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || CAPS.isEmpty() || world == null) return;
        Minecraft mc = Minecraft.getInstance();
        PoseStack pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        for (Cap c : CAPS) {
            Vec3 at = c.old.add(c.at.subtract(c.old).scale(event.getPartialTick()));
            pose.pushPose();
            pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            pose.mulPose(Axis.YP.rotationDegrees(c.yaw));
            pose.mulPose(Axis.ZP.rotationDegrees(c.lying ? 90 : c.age * 41));
            pose.scale(SCALE, SCALE, SCALE);
            MedkitView.cap(pose, buffers, LevelRenderer.getLightColor(world, net.minecraft.core.BlockPos.containing(at)));
            pose.popPose();
        }
        buffers.endBatch();
    }
}
