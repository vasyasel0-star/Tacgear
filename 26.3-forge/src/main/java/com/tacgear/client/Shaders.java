package com.tacgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacgear.TacGear;
import com.tacgear.core.Geometry;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import java.lang.reflect.Method;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Многие шейдерпаки (Iris, Oculus) не умеют полупрозрачность на существах и заливают стекло сплошным цветом.
 * С включённым шейдерпаком стекло рисуется иначе: дырявой текстурой, где пиксель либо есть, либо нет.
 */
final class Shaders {
    private Shaders() {}

    /** Прозрачное стекло: только блики. */
    private static final Identifier CLEAR = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/glass_clear.png");
    /** Тонированное забрало: мелкая шахматка. */
    private static final Identifier TINT = Identifier.fromNamespaceAndPath(TacGear.ID, "textures/misc/glass_tint.png");

    private static final Map<float[], float[]> REMAPPED = new IdentityHashMap<>();
    private static Object api;
    private static Method inUse;

    static {
        try {
            Class<?> type = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            api = type.getMethod("getInstance").invoke(null);
            inUse = type.getMethod("isShaderPackInUse");
        } catch (ReflectiveOperationException | LinkageError e) {
            inUse = null; // ни Iris, ни Oculus не установлены
        }
    }

    static boolean active() {
        if (inUse == null) return false;
        try {
            return (Boolean) inUse.invoke(api);
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    private static boolean tinted(String set) {
        return set.equals("pilot") || set.equals("tunnel_ranger") || set.equals("zone_wanderer");
    }

    static Identifier glass(String set) {
        return tinted(set) ? TINT : CLEAR;
    }

    static void emit(String set, float[] data, PoseStack pose, Buffers.Draw buffer, int light, int overlay) {
        boolean dark = tinted(set);
        MeshRender.emit(REMAPPED.computeIfAbsent(data, Shaders::remap), pose, buffer, light, overlay,
                dark ? 0.14f : 0.8f, dark ? 0.2f : 0.91f, dark ? 0.24f : 1, 1);
    }

    /** Узкую полоску стекла из атласа растягиваем на всю дырявую текстуру. */
    private static float[] remap(float[] data) {
        float[] out = data.clone();
        for (int i = 0; i < out.length; i += Geometry.STRIDE) {
            out[i + 3] = (out[i + 3] - 0.69f) / 0.04f;
            out[i + 4] = (out[i + 4] - 0.05f) / 0.9f;
        }
        return out;
    }
}
