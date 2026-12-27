package com.tacgear.client;

import net.neoforged.fml.common.EventBusSubscriber;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.BatonItem;
import com.tacgear.ModSounds;
import com.tacgear.TacGear;
import com.tacgear.core.BatonAnim;
import com.tacgear.core.GearAnim;
import com.tacgear.core.Geometry;
import com.tacgear.core.PoliceGear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** Удары дубинкой: состояние, вид от первого и третьего лица, камера. */
@EventBusSubscriber(modid = TacGear.ID, value = Dist.CLIENT)
public final class BatonMotion {
    private BatonMotion() {}

    private static final class State {
        int start = -1000, variant = BatonAnim.BACKHAND, held;
        boolean hit, landed;
        float[] fromHand, fromBody;
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();
    private static final ResourceLocation POLICE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/police.png");
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath(TacGear.ID, "textures/misc/white.png");
    /** Блоков на пиксель модели в руке от первого лица. */
    private static final float SCALE = 0.033f;

    /** Наклон дубинки в кисти для модели, которая рисуется прямо сейчас (градусы). */
    static float wrist;

    static void tick(Minecraft mc) {
        if (mc.level == null || mc.isPaused()) return;
        for (Player p : mc.level.players()) {
            State s = STATES.computeIfAbsent(p, key -> new State());
            if (!(p.getMainHandItem().getItem() instanceof BatonItem)) {
                s.held = 0;
                s.start = -1000;
                continue;
            }
            s.held++;
            int since = p.tickCount - s.start;
            if (!s.landed && s.start >= 0 && since >= (int) (BatonAnim.IMPACT * BatonAnim.ticks(s.variant))) {
                s.landed = true;
            }
            if (p.swinging && p.swingingArm == InteractionHand.MAIN_HAND && p.swingTime <= 0
                    && since >= BatonAnim.CHAIN_TICKS) {
                float t = since / (float) BatonAnim.ticks(s.variant);
                s.fromHand = t < 1 ? BatonAnim.hand(s.variant, t, s.fromHand) : null;
                s.fromBody = t < 1 ? BatonAnim.body(s.variant, t, s.fromBody) : null;
                // замахи чередуются, после паузы серия начинается с удара сверху
                s.variant = since > 30 ? BatonAnim.CHOP : s.variant ^ 1;
                s.start = p.tickCount;
                s.hit = p == mc.player && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY;
                s.landed = false;
                sound(mc, p, ModSounds.AXE_SWING.get(), 0.7f, s.variant == BatonAnim.CHOP ? 1.15f : 1.3f);
            }
        }
    }

    private static void sound(Minecraft mc, Player p, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        mc.level.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), sound, SoundSource.PLAYERS, volume,
                pitch + p.getRandom().nextFloat() * 0.06f - 0.03f, false);
    }

    /** Доля удара 0..1 или -1; при попадании время замирает в точке контакта. */
    private static float strike(Player p, State s, float partial) {
        float ticks = p.tickCount - s.start + partial, at = BatonAnim.IMPACT * BatonAnim.ticks(s.variant);
        if (s.hit && ticks > at) ticks = Math.max(at, ticks - BatonAnim.HIT_STOP);
        float t = ticks / BatonAnim.ticks(s.variant);
        return t >= 0 && t < 1 ? t : -1;
    }

    // ---------- первое лицо ----------

    static void hand(PoseStack pose, MultiBufferSource buffers, int light, LocalPlayer player, int right,
                     float partial) {
        State s = STATES.computeIfAbsent(player, key -> new State());
        float t = strike(player, s, partial);
        float[] v = t >= 0 ? BatonAnim.hand(s.variant, t, s.fromHand) : BatonAnim.REST.clone();
        float breath = (float) Math.sin((player.tickCount + partial) * 0.08f) * 0.004f;
        float down = (1 - GearAnim.smooth((s.held + partial) / 6)) * 0.6f;
        Vector3f hand = new Vector3f(right * v[0], v[1] + breath - down, v[2]);
        Vector3f dir = direction(right, v);

        Hands.arm(pose, buffers, light, player, -right, hand, new Vector3f(-right * 0.35f, 0.55f, -0.75f),
                new Vector3f(right * 0.6f, -0.2f, -1), 0.6f, 1.9f, null);

        // поворот считаем от позы покоя по кратчайшей дуге, чтобы дубинку не перекручивало в замахе
        Vector3f rest = direction(right, BatonAnim.REST);
        Quaternionf turn = new Quaternionf().rotationTo(rest, dir)
                .mul(Hands.basis(new Vector3f(rest).negate(), new Vector3f(0, -0.45f, 1)));
        Vector3f origin = new Vector3f(dir).mul(PoliceGear.BATON_GRIP * SCALE).add(hand);
        pose.pushPose();
        pose.translate(origin.x, origin.y, origin.z);
        pose.mulPose(turn);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(right * v[6]));
        pose.scale(SCALE * 16, SCALE * 16, SCALE * 16);
        MeshRender.emit(Geometry.get("police_baton", false, PoliceGear::baton), pose,
                buffers.getBuffer(RenderType.entityCutoutNoCull(POLICE)), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();

        if (t > 0.27f && t < 0.66f) trail(pose, buffers, right, s, t);
    }

    private static Vector3f direction(int right, float[] v) {
        return new Vector3f(right * v[3], v[4], v[5]).normalize();
    }

    /** Размытый след за концом дубинки. */
    private static void trail(PoseStack pose, MultiBufferSource buffers, int right, State s, float t) {
        if (Shaders.active()) return; // с шейдерами след был бы сплошной белой полосой
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(WHITE));
        int steps = 9;
        float back = 0.16f / steps, fade = GearAnim.smooth((0.66f - t) / 0.16f);
        for (int i = 0; i < steps; i++) {
            float a = t - back * i, b = a - back;
            if (b < 0.25f) break;
            float[] u = BatonAnim.hand(s.variant, a, s.fromHand), w = BatonAnim.hand(s.variant, b, s.fromHand);
            float near = 0.30f * fade * (1 - (float) i / steps), far = 0.30f * fade * (1 - (i + 1f) / steps);
            put(pose, buffer, along(right, u, 18), near);
            put(pose, buffer, along(right, u, 10), near * 0.15f);
            put(pose, buffer, along(right, w, 10), far * 0.15f);
            put(pose, buffer, along(right, w, 18), far);
        }
    }

    /** Точка на дубинке в length пикселях от хвата. */
    private static Vector3f along(int right, float[] v, float length) {
        return direction(right, v).mul(length * SCALE).add(right * v[0], v[1], v[2]);
    }

    private static void put(PoseStack pose, VertexConsumer buffer, Vector3f at, float alpha) {
        Vector3f p = pose.last().pose().transformPosition(at, new Vector3f());
        buffer.addVertex(p.x, p.y, p.z).setColor(0.9f, 0.93f, 1f, alpha).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0).setNormal(0, 1, 0);
    }

    // ---------- третье лицо ----------

    /** Вызывается перед отрисовкой игрока. */
    static void pose(LivingEntity entity, HumanoidModel<?> model, float partial) {
        wrist = 0;
        if (!(entity instanceof Player p) || !(p.getMainHandItem().getItem() instanceof BatonItem)) return;
        if (p.isSleeping() || p.isSwimming() || p.isFallFlying()) return;
        State s = STATES.get(p);
        float t = s == null ? -1 : strike(p, s, partial);
        if (t < 0) return; // вне удара руку держит обычная ванильная поза
        float[] k = BatonAnim.body(s.variant, t, s.fromBody);
        wrist = k[3];
        ArmPoses.baton(k);
        if (p.getMainArm() == HumanoidArm.RIGHT) model.rightArmPose = ArmPoses.BATON;
        else model.leftArmPose = ArmPoses.BATON;
    }

    // ---------- камера ----------

    private static float[] effects(float partial) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || !mc.options.getCameraType().isFirstPerson()
                || !(p.getMainHandItem().getItem() instanceof BatonItem)) return null;
        State s = STATES.get(p);
        if (s == null || s.start < 0) return null;
        float ticks = p.tickCount - s.start + partial;
        return ticks >= 0 && ticks < 20 ? BatonAnim.camera(s.variant, ticks, s.hit) : null;
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        float[] k = effects((float) event.getPartialTick());
        if (k == null) return;
        Minecraft mc = Minecraft.getInstance();
        float side = mc.player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        float power = mc.options.screenEffectScale().get().floatValue();
        event.setPitch(event.getPitch() + k[0] * power);
        event.setYaw(event.getYaw() + k[1] * side * power);
        event.setRoll(event.getRoll() + k[2] * side * power);
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (!event.usedConfiguredFov()) return; // руку и дубинку не растягиваем
        float[] k = effects((float) event.getPartialTick());
        if (k != null) event.setFOV(event.getFOV() + k[3] * Minecraft.getInstance().options.fovEffectScale().get());
    }
}
