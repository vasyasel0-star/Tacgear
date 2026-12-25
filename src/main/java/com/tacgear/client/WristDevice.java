package com.tacgear.client;

import com.tacgear.ModSounds;
import com.tacgear.TacArmorItem;
import com.tacgear.core.ArmorSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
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

    static void overlay(GuiGraphics g, Minecraft mc, int w, int h, float partial) {
        float t = Mth.lerp(partial, last, raise);
        if (t <= 0 || mc.level == null) return;
        float k = t * t * (3 - 2 * t);
        g.pose().pushPose();
        g.pose().translate(w * 0.27f, h + 90 - k * 165, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-8 - (1 - k) * 35));
        // рукав, перчатка и ремни
        g.fill(-48, -52, 48, 140, 0xFF4A4432);
        g.fill(-48, -52, -36, 140, 0xFF39342A);
        g.fill(-40, -84, 40, -52, 0xFF24221E);
        for (int i = 0; i < 4; i++) g.fill(-38 + i * 20, -100, -22 + i * 20, -84, 0xFF2C2925);
        g.fill(-58, -34, 58, -26, 0xFF17150F);
        g.fill(-58, 30, 58, 38, 0xFF17150F);
        // корпус и экран
        g.fill(-55, -44, 55, 46, 0xFF22241F);
        g.fill(-55, -44, 55, -41, 0xFF5A5D50);
        g.fill(-49, -37, 49, 37, 0xFF06180A);
        g.fill(42, 39, 47, 44, 0xFFE0A020);
        long day = mc.level.getDayTime() % 24000;
        String time = String.format(Locale.ROOT, "%02d:%02d", (day / 1000 + 6) % 24, day % 1000 * 60 / 1000);
        int green = 0xFF78FF78;
        g.drawString(mc.font, time, -44, -32, green, false);
        g.drawString(mc.font, mc.player.getDirection().getName().substring(0, 1).toUpperCase(Locale.ROOT), 36, -32, green, false);
        g.fill(-44, -21, 44, -20, 0x8078FF78);
        double[] xyz = {mc.player.getX(), mc.player.getY(), mc.player.getZ()};
        for (int i = 0; i < 3; i++)
            g.drawString(mc.font, "XYZ".charAt(i) + String.format(Locale.ROOT, ": %.1f", xyz[i]), -44, -15 + i * 16, green, false);
        g.pose().popPose();
    }
}
