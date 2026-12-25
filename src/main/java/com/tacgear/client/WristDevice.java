package com.tacgear.client;

import com.tacgear.ModSounds;
import com.tacgear.TacArmorItem;
import com.tacgear.core.ArmorSet;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.core.Gear;
import com.tacgear.core.GearAnim;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector3f;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import java.util.Locale;

/** Наручный прибор бродяги Зоны: рука поднимается, на экране координаты и время. */
final class WristDevice {
    private WristDevice() {}

    private static boolean open;
    private static float raise, last;

    private static boolean worn(LivingEntity e) {
        return e.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TacArmorItem item && item.set == ArmorSet.ZONE_WANDERER;
    }

    static boolean raised(LivingEntity e) {
        return open && e == Minecraft.getInstance().player;
    }

    static void toggle(Minecraft mc) {
        if (!worn(mc.player)) {
            mc.player.displayClientMessage(Component.translatable("message.tacgear.no_wrist"), true);
            return;
        }
        open = !open;
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.WRIST.get(), open ? 1 : 0.8f, 0.5f));
    }

    static void tick(Minecraft mc) {
        if (mc.player == null || !worn(mc.player)) open = false;
        last = raise;
        raise = Mth.clamp(raise + (open ? 0.14f : -0.18f), 0, 1);
    }

    /** Левая рука выезжает снизу и показывает экран. Возвращает true, пока прибор виден. */
    static boolean render(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right, float partial) {
        float t = GearAnim.smooth(Mth.lerp(partial, last, raise));
        if (t <= 0) return false;
        Vector3f hand = new Vector3f(right * 0.25f, -0.19f - (1 - t) * 0.6f, -0.76f);
        Vector3f dir = new Vector3f(right * 0.92f, 0.3f + (1 - t) * 0.5f, -0.25f);
        Vector3f back = new Vector3f(0, -0.25f, -1);
        // у левши экран остаётся читаемым: модель руки выбирается по стороне
        Hands.arm(pose, buffers, light, player, right, hand, dir, back, 0.7f, p -> {
            Hands.mesh(p, buffers, light, Hands.GEAR, "wrist", Gear::wrist);
            screen(p, buffers, player, right);
        });
        return true;
    }

    private static void screen(PoseStack pose, MultiBufferSource buffers, LocalPlayer player, int right) {
        Minecraft mc = Minecraft.getInstance();
        long day = player.level().getDayTime() % 24000;
        String[] lines = {
                String.format(Locale.ROOT, "%02d:%02d  %s", (day / 1000 + 6) % 24, day % 1000 * 60 / 1000,
                        player.getDirection().getName().substring(0, 1).toUpperCase(Locale.ROOT)),
                String.format(Locale.ROOT, "X %.1f", player.getX()),
                String.format(Locale.ROOT, "Y %.1f", player.getY()),
                String.format(Locale.ROOT, "Z %.1f", player.getZ())};
        pose.pushPose();
        // правша читает слева направо вдоль руки, левша — в обратную сторону
        pose.translate((1 + right * 2.25f) / 16f, (5.4f - right * 3) / 16f, -3.1f / 16f);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(right * 90));
        float s = 0.11f / 16;
        pose.scale(s, s / 1.0f, s);
        // рука растянута по длине в 1.5 раза — выравниваем буквы
        pose.scale(1 / 1.5f, 1, 1);
        for (int i = 0; i < lines.length; i++)
            mc.font.drawInBatch(lines[i], 0, i * 10, 0xFF78FF78, false, pose.last().pose(), buffers,
                    Font.DisplayMode.NORMAL, 0, 0xF000F0);
        pose.popPose();
    }
}
