package com.tacgear.client;

import com.tacgear.SapperShovelItem;
import com.tacgear.core.ShovelAnim;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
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
        int start = -1000, variant = 1, held, dig;
    }

    private static final Map<Player, State> STATES = new WeakHashMap<>();

    /** Наклон лопаты в кисти для модели, которая рисуется прямо сейчас (градусы). */
    static float wrist;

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
            if (p == mc.player) s.dig = digging(mc) ? 1 : 0;
            else if (p.swinging && facingBlock(p)) s.dig = 5;
            else if (s.dig > 0) s.dig--;
            // новый взмах: по мобу или по воздуху бьём, по блоку копаем
            if (s.dig > 0) s.start = -1000;
            else if (p.swinging && p.swingTime <= 0 && p.tickCount - s.start >= 6
                    && !(p == mc.player && mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK)) {
                s.start = p.tickCount;
                s.variant ^= 1;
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

    /** Доля удара 0..1 или -1, если игрок сейчас не бьёт. */
    static float strike(Player p, float partial) {
        State s = STATES.get(p);
        if (s == null) return -1;
        float t = (p.tickCount - s.start + partial) / ShovelAnim.STRIKE_TICKS;
        return t >= 0 && t < 1 ? t : -1;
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
    static void pose(LivingEntity entity, HumanoidModel<?> model, float partial) {
        wrist = 0;
        if (!(entity instanceof Player p) || !(p.getMainHandItem().getItem() instanceof SapperShovelItem)) return;
        if (p.isSleeping() || p.isSwimming() || p.isFallFlying()) return;
        Minecraft mc = Minecraft.getInstance();
        boolean right = p.getMainArm() == HumanoidArm.RIGHT;
        float t = strike(p, partial);
        State state = STATES.get(p);
        boolean dig = t < 0 && state != null && state.dig > 0;
        float[] k = t >= 0 ? ShovelAnim.bodyStrike(variant(p), t)
                : dig ? ShovelAnim.bodyDig(((p.tickCount + partial) % ShovelAnim.DIG_TICKS) / ShovelAnim.DIG_TICKS)
                : ShovelAnim.BODY_REST;
        wrist = k[3];
        ArmPoses.shovel(k, t < 0 && !dig);
        if (right) model.rightArmPose = ArmPoses.SHOVEL;
        else model.leftArmPose = ArmPoses.SHOVEL;
        // копаем двумя руками, если вторая свободна
        if (dig && p.getOffhandItem().isEmpty()) {
            if (right) model.leftArmPose = ArmPoses.SHOVEL_SUPPORT;
            else model.rightArmPose = ArmPoses.SHOVEL_SUPPORT;
        }
    }
}
