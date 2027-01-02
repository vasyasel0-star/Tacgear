package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.core.Geometry;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Выводит кэшированные вершины в буфер. */
final class MeshRender {
    private MeshRender() {}

    static void emit(float[] d, PoseStack stack, Buffers.Draw draw, int light, int overlay,
                     float r, float g, float b, float a) {
        if (d.length == 0) return;
        draw.custom(stack, (p, buffer) -> emit(d, p, buffer, light, overlay, r, g, b, a));
    }

    static void emit(float[] d, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay,
                     float r, float g, float b, float a) {
        Matrix4f matrix = pose.pose();
        Matrix3f normal = pose.normal();
        Vector3f p = new Vector3f(), n = new Vector3f();
        for (int i = 0; i < d.length; i += Geometry.STRIDE) {
            matrix.transformPosition(d[i], d[i + 1], d[i + 2], p);
            normal.transform(d[i + 5], d[i + 6], d[i + 7], n);
            buffer.addVertex(p.x, p.y, p.z).setColor(r, g, b, a).setUv(d[i + 3], d[i + 4]).setOverlay(overlay)
                    .setLight(d[i + 8] > 0 ? 0xF000F0 : light).setNormal(n.x, n.y, n.z);
        }
    }
}
