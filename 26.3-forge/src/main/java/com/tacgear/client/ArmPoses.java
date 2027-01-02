package com.tacgear.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import java.util.WeakHashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.client.IArmPoseTransformer;

/** Позы рук для снаряжения и оружия. */
public final class ArmPoses {
    private ArmPoses() {}

    /** Параметры позы на конкретное состояние отрисовки: модель позируется позже, общие поля затёрли бы друг друга. */
    static final class Params {
        float[] shovel, thrower, baton;
        boolean sway, digs, thrust;
        float grip, adjust;
    }

    private static final Map<HumanoidRenderState, Params> PARAMS = new WeakHashMap<>();

    static Params of(HumanoidRenderState state) {
        return PARAMS.computeIfAbsent(state, k -> new Params());
    }

    static final HumanoidModel.ArmPose ADJUST = HumanoidModel.ArmPose.create(
            "TACGEAR_ADJUST", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        float k = Mth.sin(of(state).adjust * Mth.PI);
        model.rightArm.xRot = Mth.lerp(k, model.rightArm.xRot, -2.5f);
        model.rightArm.yRot = Mth.lerp(k, model.rightArm.yRot, -0.45f);
    });

    static final HumanoidModel.ArmPose WRIST = HumanoidModel.ArmPose.create(
            "TACGEAR_WRIST", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        model.leftArm.xRot = -1.35f;
        model.leftArm.yRot = 0.75f;
    });

    static final HumanoidModel.ArmPose SHOVEL = HumanoidModel.ArmPose.create(
            "TACGEAR_SHOVEL", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        state.swingAnimation = 0;
        Params a = of(state);
        part.xRot = a.shovel[0] + (a.sway ? part.xRot * 0.3f : 0);
        part.yRot = side * a.shovel[1];
        part.zRot = side * a.shovel[2];
    });

    static final HumanoidModel.ArmPose SHOVEL_SUPPORT = HumanoidModel.ArmPose.create(
            "TACGEAR_SHOVEL_SUPPORT", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        Params a = of(state);
        if (a.digs) {
            part.xRot = a.shovel[0] - 0.15f;
            part.yRot = side * -0.65f;
            part.zRot = 0;
            return;
        }
        float[] to = com.tacgear.core.ShovelAnim.supportArm(a.shovel, a.thrust ? -3 : 4);
        part.xRot = Mth.lerp(a.grip, part.xRot, to[0]);
        part.yRot = Mth.lerp(a.grip, part.yRot, -side * to[1]);
        part.zRot = Mth.lerp(a.grip, part.zRot, 0);
        part.x -= side * to[2] * a.grip;
        part.z += to[3] * a.grip;
    });

    static final HumanoidModel.ArmPose THROWER = HumanoidModel.ArmPose.create(
            "TACGEAR_THROWER", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        state.swingAnimation = 0;
        part.xRot = of(state).thrower[0];
        part.yRot = side * of(state).thrower[1];
        part.zRot = side * of(state).thrower[2];
    });

    static final HumanoidModel.ArmPose BATON = HumanoidModel.ArmPose.create(
            "TACGEAR_BATON", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        state.swingAnimation = 0;
        part.xRot = of(state).baton[0];
        part.yRot = side * of(state).baton[1];
        part.zRot = side * of(state).baton[2];
    });

    static final HumanoidModel.ArmPose CHUTE = HumanoidModel.ArmPose.create(
            "TACGEAR_CHUTE", false, false, (IArmPoseTransformer) (model, state, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        part.xRot = -2.85f;
        part.yRot = 0;
        part.zRot = right ? 0.12f : -0.12f;
    });

    static void init() {
        // вызов нужен, чтобы позы создались при запуске игры
    }
}
