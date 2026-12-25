package com.tacgear.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;

/** Поза «поправляет очки»: правая рука поднимается к шлему. */
final class ArmPoses {
    private ArmPoses() {}

    static final HumanoidModel.ArmPose ADJUST = HumanoidModel.ArmPose.create("TACGEAR_ADJUST", false, (model, entity, arm) -> {
        float k = Mth.sin(GoggleState.progress(entity) * Mth.PI);
        model.rightArm.xRot = Mth.lerp(k, model.rightArm.xRot, -2.5f);
        model.rightArm.yRot = Mth.lerp(k, model.rightArm.yRot, -0.45f);
    });

    /** Левая рука поднята: смотрим на прибор. */
    static final HumanoidModel.ArmPose WRIST = HumanoidModel.ArmPose.create("TACGEAR_WRIST", false, (model, entity, arm) -> {
        model.leftArm.xRot = -1.35f;
        model.leftArm.yRot = 0.75f;
    });

    static void init() {
        // вызов нужен, чтобы поза создалась при запуске игры
    }
}
