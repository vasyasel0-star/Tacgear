package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacgear.Abilities;
import com.tacgear.Back;
import com.tacgear.TacGear;
import com.tacgear.Settings;
import com.tacgear.core.Mesh;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Руки на стропах под куполом, от первого лица. Только когда обе руки свободны. */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class ChuteHands {
    private ChuteHands() {}

    /** Тики с раскрытия: руки плавно поднимаются. */
    private static int open;

    /** Фактический FOV мира и рук: руки рисуются со своим, поэтому точки купола надо пересчитывать. */
    private static double worldFov = 70, handFov = 70;

    /** Обе руки свободны и держат лямки. */
    static boolean holding(LocalPlayer p) {
        return p != null && !p.isInvisible() && Abilities.chuteOpen(p)
                && p.getMainHandItem().isEmpty() && p.getOffhandItem().isEmpty();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov()) worldFov = event.getFOV();
        else handFov = event.getFOV();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (event.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        open = p != null && Abilities.chuteOpen(p) ? Math.min(open + 1, 10) : 0;
    }

    @SubscribeEvent
    public static void render(RenderHandEvent event) {
        LocalPlayer p = Minecraft.getInstance().player;
        if (!holding(p) || event.getHand() != InteractionHand.MAIN_HAND) return;
        event.setCanceled(true);
        float partial = event.getPartialTick();
        float t = Math.min(1, (open + partial) / 10f);
        float up = t * t * (3 - 2 * t);
        float time = p.tickCount + partial;
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();
        ResourceLocation cloth = ParachuteRender.texture(Back.get(p));
        for (int side = -1; side <= 1; side += 2) { // -1 правая, 1 левая
            int x = -side;
            float sway = 0.012f * (float) Math.sin(time * 0.11f + side);
            Vector3f hand = new Vector3f(x * (0.48f + sway), -0.55f + 0.42f * up + sway, -0.75f);
            Vector3f dir = new Vector3f(x * -0.12f, 0.85f, -0.45f).normalize();
            Hands.arm(pose, buffers, light, p, side, hand, dir, new Vector3f(x * 0.6f, -0.2f, -1), 0.8f, 1.7f, null);

            // свободный конец: две тесьмы от кулака сходятся к металлическому звену
            Vector3f link = new Vector3f(hand).add(x * 0.02f, 0.36f * up, -0.12f);
            for (int end = -1; end <= 1; end += 2)
                strip(pose, buffers, light, cloth, "chute_web", Mesh.Paint.ACCENT,
                        new Vector3f(hand).add(end * 0.028f, -0.02f, 0), new Vector3f(link).add(end * 0.008f, 0, 0),
                        0.022f, 0.006f);
            strip(pose, buffers, light, cloth, "chute_dark", Mesh.Paint.DARK,
                    new Vector3f(link).add(-0.028f, 0, 0), new Vector3f(link).add(0.028f, 0, 0), 0.014f, 0.014f);
            // петля управления в кулаке
            strip(pose, buffers, light, cloth, "chute_web", Mesh.Paint.ACCENT,
                    new Vector3f(hand).add(-0.05f, 0, 0.03f), new Vector3f(hand).add(0.05f, 0, 0.03f), 0.018f, 0.018f);

            // стропы веером от звена к куполу
            for (Vector3f top : canopyPoints(p, side, partial, pose))
                strip(pose, buffers, light, cloth, "chute_dark", Mesh.Paint.DARK, link, top, 0.004f, 0.004f);
        }
    }

    /**
     * Точки крепления на куполе в координатах рук. Переводятся из мира в камеру с поправкой на разницу FOV,
     * чтобы на экране концы строп совпадали с куполом. Без купола в кадре стропы просто уходят вверх.
     */
    private static List<Vector3f> canopyPoints(LocalPlayer p, int side, float partial, PoseStack pose) {
        List<Vector3f> out = new ArrayList<>();
        if (!Settings.CHUTE_FIRST_PERSON.get()) {
            for (int i = -1; i <= 1; i++) out.add(new Vector3f(-side * (0.5f + i * 0.2f), 2.5f, -1.5f));
            return out;
        }
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 at = p.getPosition(partial).subtract(camera.getPosition());
        // те же преобразования, что в ChuteLayer
        Matrix4f model = new Matrix4f()
                .translate((float) at.x, (float) at.y, (float) at.z)
                .rotateY((float) Math.toRadians(180 - Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)))
                .scale(-0.9375f, -0.9375f, 0.9375f)
                .translate(0, -1.501f, 0);
        float k = (float) (Math.tan(Math.toRadians(handFov) / 2) / Math.tan(Math.toRadians(worldFov) / 2));
        // убираем покачивание рук, иначе верхние концы строп ездили бы вместе с ними
        Matrix4f back = new Matrix4f(pose.last().pose()).invert();
        for (float[] a : PoliceGear.anchors(side)) {
            Vector3f w = model.transformPosition(a[0] / 16f, a[1] / 16f, a[2] / 16f, new Vector3f());
            Vector3f view = new Vector3f(-w.dot(camera.getLeftVector()) * k, w.dot(camera.getUpVector()) * k,
                    -w.dot(camera.getLookVector()));
            out.add(back.transformPosition(view));
        }
        return out;
    }

    /** Брусок от точки a до точки b с полутолщинами wide и thin. */
    private static void strip(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation texture,
                              String key, Mesh.Paint paint, Vector3f a, Vector3f b, float wide, float thin) {
        Vector3f along = new Vector3f(b).sub(a);
        float length = along.length();
        if (length < 1e-4f) return;
        pose.pushPose();
        pose.translate(a.x, a.y, a.z);
        Vector3f face = Math.abs(along.z) > 0.99f * length ? new Vector3f(0, 1, 0) : new Vector3f(0, 0, 1);
        pose.mulPose(Hands.basis(along, face));
        pose.scale(wide * 2, length, thin * 2);
        // единичный брусок: 1 блок вдоль Y, по 1 блоку в сечении
        Hands.mesh(pose, buffers, light, texture, key, m -> m.box(0, 8, 0, 8, 8, 8, paint));
        pose.popPose();
    }
}
