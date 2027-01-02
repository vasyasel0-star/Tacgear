package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.function.BiConsumer;

/** Отрисовка в 26.3 отложенная: геометрия отдаётся сборщику, а не пишется в буфер сразу. */
record Buffers(SubmitNodeCollector out) {
    Draw getBuffer(RenderType type) {
        return new Draw(out, type);
    }

    record Draw(SubmitNodeCollector out, RenderType type) {
        /** Поза копируется в момент вызова, вершины пишутся позже. */
        void custom(PoseStack pose, BiConsumer<PoseStack.Pose, VertexConsumer> body) {
            out.submitCustomGeometry(pose, type, body::accept);
        }
    }
}
