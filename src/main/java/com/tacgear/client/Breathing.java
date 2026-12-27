package com.tacgear.client;

import com.tacgear.ModSounds;
import com.tacgear.TacArmorItem;
import com.tacgear.core.Designs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;

/** Дыхание в противогазе и запотевание стекла на бегу. */
final class Breathing {
    private Breathing() {}

    private static int timer;
    private static boolean inhale;
    private static float effort, fog;

    private static boolean masked(Minecraft mc) {
        return mc.player != null && mc.player.isAlive() && !mc.player.isSpectator()
                && mc.player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TacArmorItem item
                && Designs.hasMask(item.set);
    }

    static void tick(Minecraft mc) {
        if (mc.isPaused()) return;
        if (!masked(mc)) {
            effort = fog = 0;
            timer = 10;
            inhale = true;
            return;
        }
        // после бега дыхание успокаивается постепенно
        effort = Mth.clamp(effort + (mc.player.isSprinting() ? 0.015f : -0.006f), 0, 1);
        fog = Mth.clamp(fog + (effort > 0.35f ? 0.008f : -0.012f), 0, 1);
        if (--timer > 0) return;
        float volume = com.tacgear.Settings.BREATH_VOLUME.get() / 100f;
        if (volume > 0) mc.getSoundManager().play(SimpleSoundInstance.forUI(
                (inhale ? ModSounds.BREATH_IN : ModSounds.BREATH_OUT).get(), 1 + effort * 0.2f, (0.25f + effort * 0.35f) * volume));
        timer = (int) Mth.lerp(effort, inhale ? 30 : 46, inhale ? 17 : 21);
        inhale = !inhale;
    }

    static void overlay(GuiGraphics g, int w, int h) {
        if (fog <= 0 || !com.tacgear.Settings.MASK_FOG.get()) return;
        int step = Math.max(2, h / 60);
        g.drawManaged(() -> {
            for (int i = 0; i < 14; i++) {
                float k = 1 - i / 14f;
                int color = (int) (fog * k * k * 110) << 24 | 0xD8E4E8;
                int a = i * step, b = a + step;
                g.fill(a, a, w - a, b, color);
                g.fill(a, h - b, w - a, h - a, color);
                g.fill(a, b, b, h - b, color);
                g.fill(w - b, b, w - a, h - b, color);
            }
        });
    }
}
