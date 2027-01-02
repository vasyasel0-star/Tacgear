package com.tacgear.client;

import com.tacgear.Abilities;
import com.tacgear.Settings;
import com.tacgear.TentBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderAvatarEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.ViewportEvent;


/** Камера, позы, руки от первого лица и наложения на экран. */
final class ClientEvents {
    private ClientEvents() {}

    /** Сущность по состоянию отрисовки; известна только для игроков. */
    static LivingEntity entityFor(LivingEntityRenderState state) {
        var level = Minecraft.getInstance().level;
        return level != null && state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState a
                && level.getEntity(a.id) instanceof LivingEntity le ? le : null;
    }

    static void camera(ViewportEvent.ComputeCameraAngles event) {
        ThrowClient.camera(event);
        BatonMotion.camera(event);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) return;
        float[] k = ShovelMotion.camera(mc.player, event.getPartialTick());
        if (k == null) return;
        float power = mc.options.screenEffectScale().get().floatValue() * Settings.CAMERA_SHAKE.get() / 100f;
        float side = mc.player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        event.setPitch(event.getPitch() + k[0] * power);
        event.setYaw(event.getYaw() + k[1] * side * power);
        event.setRoll(event.getRoll() + k[2] * side * power);
    }

    static void fov(ViewportEvent.ComputeFov event) {
        ChuteHands.fov(event);
        ThrowClient.punch(event);
        BatonMotion.fov(event);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !event.usedConfiguredFov()) return;
        float[] k = ShovelMotion.camera(mc.player, event.getPartialTick());
        if (k != null) event.setFOV(event.getFOV()
                + k[3] * mc.options.fovEffectScale().get().floatValue() * Settings.CAMERA_SHAKE.get() / 100f);
    }

    /** true отменяет ванильную руку. */
    static boolean hand(RenderHandEvent event) {
        if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) ChuteHands.canopy(event);
        return ChuteHands.render(event) || ThrowClient.hand(event) || GearClient.hand(event);
    }

    static boolean beforeRender(RenderLivingEvent.Pre<?, ?, ?> event) {
        if (!(event.getState() instanceof HumanoidRenderState state)) return false;
        LivingEntity entity = entityFor(state);
        if (entity == null) return false;
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (entity instanceof Player && GoggleState.moving(entity)) {
            ArmPoses.of(state).adjust = GoggleState.progress(entity);
            state.rightArmPose = ArmPoses.ADJUST;
        }
        if (entity instanceof Player jumper && Abilities.chuteOpen(jumper)) {
            state.rightArmPose = ArmPoses.CHUTE;
            state.leftArmPose = ArmPoses.CHUTE;
        }
        BatonMotion.pose(entity, state, partial);
        ShovelMotion.pose(entity, state, partial);
        ThrowClient.pose(entity, state, partial);
        if (WristDevice.raised(entity)) state.leftArmPose = ArmPoses.WRIST;
        return false;
    }

    /** В палатке спят на полу, а не на высоте кровати. */
    static boolean sleeping(RenderAvatarEvent.Pre event) {
        if (!(entityFor(event.getState()) instanceof Player p) || !p.isSleeping() || p.getSleepingPos().isEmpty()) return false;
        var state = p.level().getBlockState(p.getSleepingPos().get());
        if (state.getBlock() instanceof TentBlock) {
            var head = state.getValue(TentBlock.FACING);
            event.getPoseStack().translate(head.getStepX() * 0.45, -0.42, head.getStepZ() * 0.45);
        }
        return false;
    }

    static void overlay(GuiGraphicsExtractor g, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gui.hud.isHidden() || !mc.options.getCameraType().isFirstPerson()) return;
        int w = g.guiWidth(), h = g.guiHeight();
        GearClient.overlay(g, w, h, partialTick);
        Breathing.overlay(g, w, h);
        if (mc.player.isUsingItem() && mc.player.getUseItem().getItem() instanceof com.tacgear.MedkitItem) {
            int done = 80 * (com.tacgear.MedkitItem.USE_TICKS - mc.player.getUseItemRemainingTicks()) / com.tacgear.MedkitItem.USE_TICKS;
            g.fill(w / 2 - 41, h / 2 + 19, w / 2 + 41, h / 2 + 24, 0xA0000000);
            g.fill(w / 2 - 40, h / 2 + 20, w / 2 - 40 + done, h / 2 + 23, 0xFFE05050);
        }
        float p = GoggleState.progress(mc.player);
        if (p > 0 && p < 1) {
            int size = h / 3, y = (int) (-size + p * (h / 2f + size / 2f));
            g.fill(w / 2 - size - 8, y, w / 2 - 8, y + size, 0xF0101210);
            g.fill(w / 2 + 8, y, w / 2 + size + 8, y + size, 0xF0101210);
            g.fill(w / 2 - 8, y + size / 3, w / 2 + 8, y + size / 2, 0xF0101210);
        } else if (p >= 1) {
            float rx = w * 0.56f, ry = h * 0.66f;
            for (int y = 0; y < h; y += 2) {
                float dy = (y + 1 - h / 2f) / ry;
                int edge = (int) (w / 2f - rx * Math.sqrt(Math.max(0, 1 - dy * dy)));
                if (edge > 0) {
                    g.fill(0, y, edge, y + 2, 0xE0000000);
                    g.fill(w - edge, y, w, y + 2, 0xE0000000);
                }
                if (y % 4 == 0) g.fill(0, y, w, y + 1, 0x18000000);
            }
            g.text(mc.font, "THERMAL", 8, 8, 0xFF7CFF7C);
        }
    }
}
