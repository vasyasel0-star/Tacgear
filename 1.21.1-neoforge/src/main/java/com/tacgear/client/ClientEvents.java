package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.tacgear.Network;
import com.tacgear.TacGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.event.tick;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    /** Толчок камеры при ударе лопатой. Сила зависит от настройки «Эффекты искажения». */
    @SubscribeEvent
    public static void camera(net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float[] k = ShovelMotion.camera(mc.player, (float) event.getPartialTick());
        if (k == null) return;
        float power = mc.options.screenEffectScale().get().floatValue() * com.tacgear.Settings.CAMERA_SHAKE.get() / 100f;
        event.setPitch(event.getPitch() + k[0] * power);
        // у левши горизонтальный удар идёт в другую сторону
        float side = mc.player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        event.setYaw(event.getYaw() + k[1] * side * power);
        event.setRoll(event.getRoll() + k[2] * side * power);
    }

    @SubscribeEvent
    public static void fov(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !event.usedConfiguredFov()) return; // руку и лопату не растягиваем
        float[] k = ShovelMotion.camera(mc.player, (float) event.getPartialTick());
        if (k != null) event.setFOV(event.getFOV() + k[3] * mc.options.fovEffectScale().get() * com.tacgear.Settings.CAMERA_SHAKE.get() / 100);
    }

    private static final Set<Object> LAYERED = Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void beforeRender(RenderLivingEvent.Pre event) {
        LivingEntityRenderer renderer = event.getRenderer();
        EntityModel model = renderer.getModel();
        if (LAYERED.add(renderer)) {
            if (model instanceof HumanoidModel) {
                renderer.addLayer(new BackpackLayer(renderer));
            }
            renderer.addLayer(new ThermalLayer(renderer));
        }
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player && model instanceof HumanoidModel<?> humanoid && GoggleState.moving(entity)) {
            humanoid.rightArmPose = ArmPoses.ADJUST;
        }
        if (entity instanceof Player jumper && model instanceof HumanoidModel<?> humanoid && com.tacgear.Abilities.chuteOpen(jumper)) {
            humanoid.rightArmPose = ArmPoses.CHUTE;
            humanoid.leftArmPose = ArmPoses.CHUTE;
        }
        ShovelMotion.wrist = 0;
        BatonMotion.wrist = 0;
        if (model instanceof HumanoidModel<?> humanoid) BatonMotion.pose(entity, humanoid, event.getPartialTick());
        if (model instanceof HumanoidModel<?> humanoid) ShovelMotion.pose(entity, humanoid, event.getPartialTick());
        if (model instanceof HumanoidModel<?> humanoid) ThrowClient.pose(entity, humanoid, event.getPartialTick());
        if (model instanceof HumanoidModel<?> humanoid && WristDevice.raised(entity)) {
            humanoid.leftArmPose = ArmPoses.WRIST;
        }
    }

    @SubscribeEvent
    public static void afterRender(RenderLivingEvent.Post<?, ?> event) {
        BatonMotion.wrist = 0;
        ShovelMotion.wrist = 0;
    }

    /** В палатке спят на полу, а не на высоте кровати. */
    @SubscribeEvent
    public static void sleeping(RenderPlayerEvent.Pre event) {
        Player p = event.getEntity();
        if (!p.isSleeping() || p.getSleepingPos().isEmpty()) return;
        var state = p.level().getBlockState(p.getSleepingPos().get());
        if (!(state.getBlock() instanceof com.tacgear.TentBlock)) return;
        var head = state.getValue(com.tacgear.TentBlock.FACING);
        event.getPoseStack().translate(head.getStepX() * 0.45, -0.42, head.getStepZ() * 0.45);
    }

    @SubscribeEvent
    public static void key(net.neoforged.neoforge.client.event.InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null || event.getAction() != 1
                || !ModClientEvents.CHUTE_KEY.matches(event.getKey(), event.getScanCode())) return;
        if (com.tacgear.Abilities.deploy(mc.player)) Network.openChute();
    }

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        while (ModClientEvents.GOGGLES_KEY.consumeClick()) {
            if (mc.player == null) continue;
            if (GoggleState.hasThermalHelmet(mc.player)) Network.toggleGoggles();
            else if (modHelmet(mc.player)) mc.player.displayClientMessage(Component.translatable("message.tacgear.no_goggles"), true);
        }
        while (ModClientEvents.LAMP_KEY.consumeClick()) {
            if (mc.player == null) continue;
            if (mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem() instanceof com.tacgear.TacArmorItem item
                    && com.tacgear.core.Designs.hasLamp(item.set)) Network.toggleLamp();
            else if (modHelmet(mc.player)) mc.player.displayClientMessage(Component.translatable("message.tacgear.no_lamp"), true);
        }
        while (ModClientEvents.WRIST_KEY.consumeClick()) {
            if (mc.player != null) WristDevice.toggle(mc);
        }
        Thermal.tick();
        Breathing.tick(mc);
        WristDevice.tick(mc);
        LighterRender.tick(mc);
        ShovelMotion.tick(mc);
        BatonMotion.tick(mc);
    }

    /** Подсказки об ошибках показываем только тем, кто носит шлем из мода. */
    private static boolean modHelmet(Player p) {
        return p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).getItem() instanceof com.tacgear.TacArmorItem;
    }

    @SubscribeEvent
    public static void overlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) return;
        GuiGraphics g = event.getGuiGraphics();
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        GearClient.overlay(g, w, h, event.getPartialTick());
        Breathing.overlay(g, w, h);
        if (mc.player.isUsingItem() && mc.player.getUseItem().getItem() instanceof com.tacgear.MedkitItem) {
            int done = 80 * (com.tacgear.MedkitItem.USE_TICKS - mc.player.getUseItemRemainingTicks()) / com.tacgear.MedkitItem.USE_TICKS;
            g.fill(w / 2 - 41, h / 2 + 19, w / 2 + 41, h / 2 + 24, 0xA0000000);
            g.fill(w / 2 - 40, h / 2 + 20, w / 2 - 40 + done, h / 2 + 23, 0xFFE05050);
        }
        float p = GoggleState.progress(mc.player);
        if (p > 0 && p < 1) {
            // окуляры опускаются на глаза (или поднимаются)
            int size = h / 3, y = (int) (-size + p * (h / 2f + size / 2f));
            g.fill(w / 2 - size - 8, y, w / 2 - 8, y + size, 0xF0101210);
            g.fill(w / 2 + 8, y, w / 2 + size + 8, y + size, 0xF0101210);
            g.fill(w / 2 - 8, y + size / 3, w / 2 + 8, y + size / 2, 0xF0101210);
        } else if (p >= 1) {
            // затемнение по краям окуляра и строки развёртки
            float rx = w * 0.56f, ry = h * 0.66f;
            g.drawManaged(() -> {
            for (int y = 0; y < h; y += 2) {
                float dy = (y + 1 - h / 2f) / ry;
                int edge = (int) (w / 2f - rx * Math.sqrt(Math.max(0, 1 - dy * dy)));
                if (edge > 0) {
                    g.fill(0, y, edge, y + 2, 0xE0000000);
                    g.fill(w - edge, y, w, y + 2, 0xE0000000);
                }
                if (y % 4 == 0) g.fill(0, y, w, y + 1, 0x18000000);
            }
            });
            g.drawString(mc.font, "THERMAL", 8, 8, 0xFF7CFF7C);
        }
    }
}
