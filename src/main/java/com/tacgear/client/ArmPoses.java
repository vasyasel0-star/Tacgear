package com.tacgear.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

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

    private static float[] shovel = {0, 0, 0, 0};
    private static boolean sway;

    static void shovel(float[] pose, boolean walking) {
        shovel = pose;
        sway = walking;
    }

    /** Рука с лопатой: позы из {@link com.tacgear.core.ShovelAnim}. */
    static final HumanoidModel.ArmPose SHOVEL = HumanoidModel.ArmPose.create("TACGEAR_SHOVEL", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        // при ходьбе рука слегка покачивается, а не застывает
        part.xRot = shovel[0] + (sway ? part.xRot * 0.3f : 0);
        part.yRot = side * shovel[1];
        part.zRot = side * shovel[2];
    });

    /** Вторая рука держит черенок во время копания. */
    static final HumanoidModel.ArmPose SHOVEL_SUPPORT = HumanoidModel.ArmPose.create("TACGEAR_SHOVEL_SUPPORT", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        part.xRot = shovel[0] - 0.15f;
        part.yRot = side * -0.65f;
        part.zRot = 0;
    });

    static void init() {
        // вызов нужен, чтобы поза создалась при запуске игры
    }
}
