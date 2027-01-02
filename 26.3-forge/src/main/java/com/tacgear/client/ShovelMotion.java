package com.tacgear.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import com.tacgear.ModSounds;
import com.tacgear.SapperShovelItem;
import com.tacgear.core.ShovelAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** Состояние ударов и копания лопатой и поза игрока от третьего лица. */
final class ShovelMotion {
    private ShovelMotion() {}

    private static final class State {
        int start = -1000, variant = 1, held, dig, phase, idle;
        boolean hit, landed;
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();


    static void tick(Minecraft mc) {
        if (mc.level == null || mc.isPaused()) return;
        for (Player p : mc.level.players()) {
            State s = STATES.computeIfAbsent(p, key -> new State());
            if (!(p.getMainHandItem().getItem() instanceof SapperShovelItem)) {
                s.held = 0;
                s.start = -1000;
                s.dig = 0;
                continue;
            }
            s.held++;
            // копает ли игрок: про себя знаем точно, про других судим по взмахам и взгляду
            boolean working = p == mc.player
                    ? digging(mc) || p.isSwinging() && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK
                    : p.isSwinging() && facingBlock(p);
            if (working) s.dig = 8;
            else if (s.dig > 0) s.dig--;
            // цикл копания идёт только во время работы и не сбивается между соседними блоками
            if (s.dig > 0) {
                s.phase++;
                s.idle = 0;
            } else if (++s.idle > 30) s.phase = 0;
            if (!s.landed && s.start >= 0 && p.tickCount - s.start >= (int) ShovelAnim.impactTick(s.variant)) {
                s.landed = true;
                sound(mc, p, s);
            }
            // новый взмах: по мобу или по воздуху бьём, по блоку копаем
            if (s.dig > 0) s.start = -1000;
            else if (Swing.started(p) && p.tickCount - s.start >= ShovelAnim.strikeTicks(s.variant)
                    && !(p == mc.player && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK)) {
                // после паузы серия снова начинается с укола
                s.variant = p.tickCount - s.start > 30 ? 0 : s.variant ^ 1;
                s.start = p.tickCount;
                // попадание: в начале удара под прицелом было живое существо
                s.hit = p == mc.player && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY;
                s.landed = false;
                // замах слышно сразу, в начале движения
                mc.level.playLocalSound(p.getX(), p.getY() + 1, p.getZ(), ModSounds.SHOVEL_WINDUP.get(),
                        SoundSource.PLAYERS, 0.8f, (s.variant == 0 ? 0.95f : 1.08f) + p.getRandom().nextFloat() * 0.06f - 0.03f, false);
            }
        }
    }

    /** Перед игроком в пределах досягаемости блок, и никто не стоит между ними. */
    private static boolean facingBlock(Player p) {
        HitResult hit = p.pick(4.5, 1, false);
        if (hit.getType() != HitResult.Type.BLOCK) return false;
        Vec3 eye = p.getEyePosition(), end = hit.getLocation();
        return p.level().getEntities(p, new AABB(eye, end).inflate(1),
                e -> e instanceof LivingEntity && e.getBoundingBox().inflate(0.3).clip(eye, end).isPresent()).isEmpty();
    }

    private static boolean digging(Minecraft mc) {
        return mc.gameMode != null && mc.gameMode.isDestroying();
    }

    /** Глухой удар, если лопата попала в цель. Свист играет с начала замаха. */
    private static void sound(Minecraft mc, Player p, State s) {
        // звук попадания убран
    }

    /** Тики с начала удара; при попадании время замирает на крайней точке. */
    private static float elapsed(Player p, State s, float partial) {
        float ticks = p.tickCount - s.start + partial;
        float at = ShovelAnim.impactTick(s.variant);
        return s.hit && ticks > at ? Math.max(at, ticks - ShovelAnim.HIT_STOP) : ticks;
    }

    /** Доля удара 0..1 или -1, если игрок сейчас не бьёт. */
    static float strike(Player p, float partial) {
        State s = STATES.get(p);
        if (s == null) return -1;
        float t = elapsed(p, s, partial) / ShovelAnim.strikeTicks(s.variant);
        return t >= 0 && t < 1 ? t : -1;
    }

    /** Толчок камеры от удара или null. */
    static float[] camera(Player p, float partial) {
        State s = STATES.get(p);
        if (s == null || s.start < 0) return null;
        float ticks = p.tickCount - s.start + partial;
        return ticks >= 0 && ticks < 20 ? ShovelAnim.camera(s.variant, ticks, s.hit) : null;
    }

    /** Копает ли игрок сейчас. */
    static boolean digs(Player p) {
        State s = STATES.get(p);
        return s != null && s.dig > 0;
    }

    /** Доля цикла копания 0..1. */
    static float digCycle(Player p, float partial) {
        State s = STATES.get(p);
        if (s == null) return 0;
        float t = s.phase + (s.dig > 0 ? partial : 0);
        return t % ShovelAnim.DIG_TICKS / ShovelAnim.DIG_TICKS;
    }

    static int variant(Player p) {
        State s = STATES.get(p);
        return s == null ? 0 : s.variant;
    }

    /** 0 сразу после доставания, 1 когда лопата уже в руке. */
    static float ready(Player p, float partial) {
        State s = STATES.get(p);
        return s == null ? 1 : com.tacgear.core.GearAnim.smooth((s.held + partial) / 6);
    }

    /** Поза третьего лица. Вызывается перед отрисовкой игрока. */
    static void pose(LivingEntity entity, HumanoidRenderState state, float partial) {
        if (!(entity instanceof Player p) || !(p.getMainHandItem().getItem() instanceof SapperShovelItem)) return;
        if (p.isSleeping() || p.isSwimming() || p.isFallFlying()) return;
        boolean right = p.getMainArm() == HumanoidArm.RIGHT;
        float t = strike(p, partial);
        boolean dig = t < 0 && digs(p);
        float[] k = body(p, t, dig, partial);
        float grip = dig ? 1 : t >= 0 ? ShovelAnim.support(variant(p), t) : 0;
        ArmPoses.Params a = ArmPoses.of(state);
        a.shovel = k;
        a.sway = t < 0 && !dig;
        a.grip = grip;
        a.digs = dig;
        a.thrust = variant(p) == 0;
        if (right) state.rightArmPose = ArmPoses.SHOVEL;
        else state.leftArmPose = ArmPoses.SHOVEL;
        // копаем и бьём наотмашь двумя руками, если вторая свободна
        if (grip > 0 && p.getOffhandItem().isEmpty()) {
            if (right) state.leftArmPose = ArmPoses.SHOVEL_SUPPORT;
            else state.rightArmPose = ArmPoses.SHOVEL_SUPPORT;
        }
    }

    private static float[] body(Player p, float t, boolean dig, float partial) {
        return t >= 0 ? ShovelAnim.bodyStrike(variant(p), t)
                : dig ? ShovelAnim.bodyDig(digCycle(p, partial))
                : ShovelAnim.BODY_REST;
    }

    /** Наклон лопаты в кисти у того, кто держит именно этот предмет (градусы). */
    static float wrist(ItemStack stack) {
        var level = Minecraft.getInstance().level;
        if (level == null) return 0;
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (Player p : level.players()) {
            if (p.getMainHandItem() != stack || p.isSleeping() || p.isSwimming() || p.isFallFlying()) continue;
            float t = strike(p, partial);
            return body(p, t, t < 0 && digs(p), partial)[3];
        }
        return 0;
    }
}
