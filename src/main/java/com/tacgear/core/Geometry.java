package com.tacgear.core;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Кэш готовых вершин: форма строится один раз, а не каждый кадр. */
public final class Geometry {
    private Geometry() {}

    /** x, y, z, u, v, nx, ny, nz, glow */
    public static final int STRIDE = 9;

    private static final Map<String, float[]> CACHE = new HashMap<>();

    public static float[] get(String key, boolean glass, Consumer<Mesh> design) {
        return CACHE.computeIfAbsent(glass ? key + "#glass" : key, k -> build(glass, design));
    }

    private static float[] build(boolean glass, Consumer<Mesh> design) {
        Builder out = new Builder();
        Mesh mesh = new Mesh(out);
        mesh.glassPass = glass;
        design.accept(mesh);
        return java.util.Arrays.copyOf(out.data, out.size);
    }

    private static final class Builder implements Mesh.Sink {
        float[] data = new float[4096];
        int size;

        @Override
        public void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz, boolean glow) {
            if (size + STRIDE > data.length) data = java.util.Arrays.copyOf(data, data.length * 2);
            float[] p = {x / 16f, y / 16f, z / 16f, u, v, nx, ny, nz, glow ? 1 : 0};
            System.arraycopy(p, 0, data, size, STRIDE);
            size += STRIDE;
        }
    }
}
