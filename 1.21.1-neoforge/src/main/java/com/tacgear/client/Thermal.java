package com.tacgear.client;

import com.tacgear.TacGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Тепловизор: зелёный шейдер и подсветка в темноте. Только клиент. */
public final class Thermal {
    private Thermal() {}

    public static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/white.png");
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "shaders/post/thermal.json");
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

        PostChain current = mc.gameRenderer.currentEffect();
        boolean ours = current != null && current.getName().equals(SHADER.toString());
        if (on && !ours) mc.gameRenderer.loadEffect(SHADER);
        else if (!on && ours) mc.gameRenderer.shutdownEffect();

        // Яркость как у ночного зрения, но только на клиенте: на сервер не влияет.
        boolean light = on && !(mc.screen instanceof AbstractContainerScreen<?>);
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
