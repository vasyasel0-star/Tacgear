package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.Abilities;
import com.tacgear.Back;
import com.tacgear.TacGear;
import com.tacgear.core.Mesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** Руки на стропах под куполом, от первого лица. Только когда обе руки свободны. */
@Mod.EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ChuteHands {
    private ChuteHands() {}

    /** Тики с раскрытия: руки плавно поднимаются. */
    private static int open;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        open = p != null && Abilities.chuteOpen(p) ? Math.min(open + 1, 10) : 0;
    }

    @SubscribeEvent
    public static void render(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isInvisible() || !Abilities.chuteOpen(p) || event.getHand() != InteractionHand.MAIN_HAND
                || !p.getMainHandItem().isEmpty() || !p.getOffhandItem().isEmpty()) return;
        event.setCanceled(true);
        float t = Math.min(1, (open + event.getPartialTick()) / 10f);
        float up = t * t * (3 - 2 * t);
        float time = p.tickCount + event.getPartialTick();
        PoseStack pose = event.getPoseStack();
        for (int side = -1; side <= 1; side += 2) { // -1 правая, 1 левая
            int x = -side;
            float sway = 0.012f * (float) Math.sin(time * 0.11f + side);
            Vector3f hand = new Vector3f(x * (0.48f + sway), -0.55f + 0.42f * up + sway, -0.75f);
            Vector3f dir = new Vector3f(x * -0.12f, 0.85f, -0.45f).normalize();
            Hands.arm(pose, event.getMultiBufferSource(), event.getPackedLight(), p, side, hand, dir,
                    new Vector3f(x * 0.6f, -0.2f, -1), 0.8f, 1.7f, null);
            // лямка от кисти вверх к куполу и петля управления
            pose.pushPose();
            pose.translate(hand.x, hand.y, hand.z);
            Hands.mesh(pose, event.getMultiBufferSource(), event.getPackedLight(),
                    ParachuteRender.texture(Back.get(p)), "chute_riser", m -> {
                        m.box(0, 5.5f, -1.2f, 0.28f, 6.5f, 0.1f, Mesh.Paint.DARK);
                        m.box(0, -0.2f, -1.25f, 0.8f, 0.3f, 0.3f, Mesh.Paint.ACCENT);
                    });
            pose.popPose();
        }
    }
}
