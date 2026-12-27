package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/** Мост между математикой Minecraft 1.19.2 и JOML. */
final class Compat {
    private Compat() {}

    private static final FloatBuffer BUF = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();

    static Matrix4f pose(PoseStack pose) {
        BUF.clear();
        pose.last().pose().store(BUF);
        BUF.rewind();
        return new Matrix4f().set(BUF);
    }

    static Matrix3f normal(PoseStack pose) {
        BUF.clear();
        pose.last().normal().store(BUF);
        BUF.rewind();
        return new Matrix3f().set(BUF);
    }

    static void mul(PoseStack pose, Quaternionf q) {
        pose.mulPose(new Quaternion(q.x, q.y, q.z, q.w));
    }

    static org.joml.Vector3f vec(com.mojang.math.Vector3f v) {
        return new org.joml.Vector3f(v.x(), v.y(), v.z());
    }
}
