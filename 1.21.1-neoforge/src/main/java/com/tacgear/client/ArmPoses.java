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
    private static boolean sway, digs, thrust;
    private static float grip;

    static void shovel(float[] pose, boolean walking, float support, boolean digging, boolean stab) {
        thrust = stab;
        grip = support;
        digs = digging;
        shovel = pose;
        sway = walking;
    }

    /** Рука с лопатой: позы из {@link com.tacgear.core.ShovelAnim}. */
    static final HumanoidModel.ArmPose SHOVEL = HumanoidModel.ArmPose.create("TACGEAR_SHOVEL", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        model.attackTime = 0; // ванильный быстрый взмах поверх наших анимаций не нужен
        // при ходьбе рука слегка покачивается, а не застывает
        part.xRot = shovel[0] + (sway ? part.xRot * 0.3f : 0);
        part.yRot = side * shovel[1];
        part.zRot = side * shovel[2];
    });

    /** Вторая рука держит черенок во время копания и обратного маха. */
    static final HumanoidModel.ArmPose SHOVEL_SUPPORT = HumanoidModel.ArmPose.create("TACGEAR_SHOVEL_SUPPORT", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        if (digs) {
            part.xRot = shovel[0] - 0.15f;
            part.yRot = side * -0.65f;
            part.zRot = 0;
            return;
        }
        float[] to = com.tacgear.core.ShovelAnim.supportArm(shovel, thrust ? -3 : 4);
        part.xRot = Mth.lerp(grip, part.xRot, to[0]);
        part.yRot = Mth.lerp(grip, part.yRot, -side * to[1]);
        part.zRot = Mth.lerp(grip, part.zRot, 0);
        part.x -= side * to[2] * grip;
        part.z += to[3] * grip;
    });

    private static float[] thrower = {0, 0, 0};

    static void thrower(float[] pose) {
        thrower = pose;
    }

    /** Рука с томагавком или ножом: замах, бросок, удары. */
    static final HumanoidModel.ArmPose THROWER = HumanoidModel.ArmPose.create("TACGEAR_THROWER", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        model.attackTime = 0;
        part.xRot = thrower[0];
        part.yRot = side * thrower[1];
        part.zRot = side * thrower[2];
    });

    private static float[] baton = {0, 0, 0, 0};

    static void baton(float[] pose) {
        baton = pose;
    }

    /** Рука с дубинкой во время удара: позы из {@link com.tacgear.core.BatonAnim}. */
    static final HumanoidModel.ArmPose BATON = HumanoidModel.ArmPose.create("TACGEAR_BATON", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        int side = right ? 1 : -1;
        model.attackTime = 0;
        part.xRot = baton[0];
        part.yRot = side * baton[1];
        part.zRot = side * baton[2];
    });

    /** Под куполом: обе руки вверх, на свободных концах. */
    static final HumanoidModel.ArmPose CHUTE = HumanoidModel.ArmPose.create("TACGEAR_CHUTE", false, (model, entity, arm) -> {
        boolean right = arm == HumanoidArm.RIGHT;
        ModelPart part = right ? model.rightArm : model.leftArm;
        part.xRot = -2.85f;
        part.yRot = 0;
        part.zRot = right ? 0.12f : -0.12f;
    });

    static void init() {
        // вызов нужен, чтобы поза создалась при запуске игры
    }
}
