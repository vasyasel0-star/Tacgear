package com.tacgear.core;

/** Позы от первого лица для правой руки: {кисть xyz, направление руки xyz, клинок xyz}. */
public final class GearAnim {
    private GearAnim() {}

    private static final float[] REST = {0.36f, -0.29f, -0.78f, -0.7f, 0.25f, -0.67f, -0.05f, 0.97f, -0.22f};
    private static final float[] TIME = {0, 0.24f, 0.44f, 0.64f, 1};
    /** Замах, удар, доводка. */
    private static final float[][][] COMBO = {
            {{0.55f, -0.12f, -0.7f, -0.2f, 0.85f, -0.36f, 0.45f, 0.85f, -0.2f},
             {0.02f, -0.28f, -0.85f, -0.65f, 0.55f, -0.34f, -0.85f, 0.15f, -0.55f},
             {-0.26f, -0.46f, -0.74f, -0.8f, 0.4f, -0.32f, -0.9f, -0.4f, -0.2f}},
            {{-0.14f, -0.28f, -0.68f, -0.85f, 0.65f, -0.23f, -0.95f, 0.25f, 0.05f},
             {0.2f, -0.24f, -0.9f, -0.3f, 0.6f, -0.41f, -0.1f, 0.2f, -1.0f},
             {0.56f, -0.26f, -0.7f, 0.05f, 0.7f, -0.38f, 0.95f, 0.2f, -0.2f}},
            {{0.48f, -0.32f, -0.5f, -0.3f, 0.6f, -0.41f, -0.2f, 0.45f, -1.0f},
             {0.16f, -0.19f, -1.12f, -0.35f, 0.45f, -0.43f, -0.12f, 0.45f, -1.0f},
             {0.19f, -0.21f, -1.04f, -0.35f, 0.47f, -0.43f, -0.12f, 0.45f, -1.0f}}};

    public static float[] knife(int combo, float t) {
        if (t <= 0 || t >= 1) return REST.clone();
        float[][] c = COMBO[Math.floorMod(combo, COMBO.length)];
        float[][] k = {REST, c[0], c[1], c[2], REST};
        int i = 0;
        while (t > TIME[i + 1]) i++;
        float u = (t - TIME[i]) / (TIME[i + 1] - TIME[i]);
        // замах замедляется, удар разгоняется, доводка гаснет
        u = i == 0 ? 1 - (1 - u) * (1 - u) : i == 1 ? u * u : i == 2 ? 1 - (1 - u) * (1 - u) : u * u * (3 - 2 * u);
        float[] r = new float[9];
        for (int j = 0; j < 9; j++) r[j] = k[i][j] + (k[i + 1][j] - k[i][j]) * u;
        return r;
    }

    /** Плавный переход 0..1. */
    public static float smooth(float t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }
}
