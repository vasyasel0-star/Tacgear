package com.tacgear.client;

import com.tacgear.TacGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Тепловизор: зелёный шейдер и подсветка в темноте. Только клиент. */
public final class Thermal {
    private Thermal() {}

    public static final Identifier WHITE = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/white.png");
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath(TacGear.ID, "thermal");
    private static boolean ownLight;

    public static boolean active() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.getCameraEntity() == mc.player
                && mc.options.getCameraType().isFirstPerson() && GoggleState.progress(mc.player) >= 1;
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            ownLight = false;
            return;
        }
        boolean on = active();

        var effects = player.getActivePostEffects();
        if (on != effects.contains(SHADER)) {
            var list = new java.util.ArrayList<>(effects);
            if (on) list.add(SHADER);
            else list.remove(SHADER);
            player.setActivePostEffects(list);
        }
        // Яркость как у ночного зрения, но только на клиенте: на сервер не влияет.
        boolean light = on && !(mc.gui.screen() instanceof AbstractContainerScreen<?>);
        MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
        if (light && (effect == null || ownLight)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
            ownLight = true;
        } else if (!light && ownLight) {
            if (effect != null && !effect.isVisible() && effect.getDuration() <= 400)
                player.removeEffectNoUpdate(MobEffects.NIGHT_VISION);
            ownLight = false;
        }
    }
}
